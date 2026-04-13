package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.enums.TransactionTypeEnum;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.SnowflakeIdGenerator;
import com.campus.runner.service.dto.WithdrawApplyDTO;
import com.campus.runner.service.entity.TransactionRecord;
import com.campus.runner.service.entity.Wallet;
import com.campus.runner.service.entity.WithdrawApply;
import com.campus.runner.service.mapper.TransactionRecordMapper;
import com.campus.runner.service.mapper.WalletMapper;
import com.campus.runner.service.mapper.WithdrawApplyMapper;
import com.campus.runner.service.service.WalletService;
import com.campus.runner.service.vo.TransactionRecordVO;
import com.campus.runner.service.vo.WalletVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

    @Autowired
    private WalletMapper walletMapper;

    @Autowired
    private TransactionRecordMapper transactionRecordMapper;

    @Autowired
    private WithdrawApplyMapper withdrawApplyMapper;

    @Override
    public WalletVO getWalletInfo(Long userId) {
        Wallet wallet = getWalletByUserId(userId);
        WalletVO vo = new WalletVO();
        BeanUtil.copyProperties(wallet, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, BigDecimal amount, String paymentMethod) {
        Wallet wallet = getWalletByUserId(userId);
        
        BigDecimal balanceBefore = wallet.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        wallet.setBalance(balanceAfter);
        updateById(wallet);
        
        createTransactionRecord(userId, null, TransactionTypeEnum.RECHARGE.getCode(), 
                amount, balanceBefore, balanceAfter, paymentMethod, null, "充值");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(Long userId, BigDecimal amount) {
        Wallet wallet = getWalletByUserId(userId);
        
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }
        
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setFrozenAmount(wallet.getFrozenAmount().add(amount));
        
        updateById(wallet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreeze(Long userId, BigDecimal amount) {
        Wallet wallet = getWalletByUserId(userId);
        
        if (wallet.getFrozenAmount().compareTo(amount) < 0) {
            throw new BusinessException("冻结金额不足");
        }
        
        wallet.setFrozenAmount(wallet.getFrozenAmount().subtract(amount));
        wallet.setBalance(wallet.getBalance().add(amount));
        
        updateById(wallet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deduct(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = getWalletByUserId(userId);
        
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }
        
        BigDecimal balanceBefore = wallet.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(amount);
        
        wallet.setBalance(balanceAfter);
        updateById(wallet);
        
        createTransactionRecord(userId, orderId, TransactionTypeEnum.PAY.getCode(), 
                amount, balanceBefore, balanceAfter, "balance", null, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void income(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = getWalletByUserId(userId);
        
        BigDecimal balanceBefore = wallet.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        wallet.setBalance(balanceAfter);
        wallet.setTotalIncome(wallet.getTotalIncome().add(amount));
        
        updateById(wallet);
        
        createTransactionRecord(userId, orderId, TransactionTypeEnum.INCOME.getCode(), 
                amount, balanceBefore, balanceAfter, "balance", null, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(Long userId, WithdrawApplyDTO applyDTO) {
        Wallet wallet = getWalletByUserId(userId);
        
        if (wallet.getBalance().compareTo(applyDTO.getAmount()) < 0) {
            throw new BusinessException("余额不足");
        }
        
        WithdrawApply apply = new WithdrawApply();
        BeanUtil.copyProperties(applyDTO, apply);
        apply.setApplyNo(SnowflakeIdGenerator.generateOrderNo("WD"));
        apply.setUserId(userId);
        apply.setStatus(0);
        
        withdrawApplyMapper.insert(apply);
        
        BigDecimal balanceBefore = wallet.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(applyDTO.getAmount());
        
        wallet.setBalance(balanceAfter);
        wallet.setTotalWithdraw(wallet.getTotalWithdraw().add(applyDTO.getAmount()));
        
        updateById(wallet);
        
        createTransactionRecord(userId, null, TransactionTypeEnum.WITHDRAW.getCode(), 
                applyDTO.getAmount(), balanceBefore, balanceAfter, null, null, "提现申请");
    }

    @Override
    public Page<TransactionRecordVO> getTransactionRecords(Long userId, Integer type, Integer pageNum, Integer pageSize) {
        Page<TransactionRecord> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<TransactionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransactionRecord::getUserId, userId);
        
        if (type != null) {
            wrapper.eq(TransactionRecord::getType, type);
        }
        
        wrapper.orderByDesc(TransactionRecord::getCreateTime);
        
        Page<TransactionRecord> recordPage = transactionRecordMapper.selectPage(page, wrapper);
        
        Page<TransactionRecordVO> resultPage = new Page<>();
        resultPage.setCurrent(recordPage.getCurrent());
        resultPage.setSize(recordPage.getSize());
        resultPage.setTotal(recordPage.getTotal());
        resultPage.setPages(recordPage.getPages());
        
        List<TransactionRecordVO> voList = recordPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);
        
        return resultPage;
    }

    private Wallet getWalletByUserId(Long userId) {
        LambdaQueryWrapper<Wallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wallet::getUserId, userId);
        Wallet wallet = walletMapper.selectOne(wrapper);
        
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setFrozenAmount(BigDecimal.ZERO);
            wallet.setTotalIncome(BigDecimal.ZERO);
            wallet.setTotalWithdraw(BigDecimal.ZERO);
            wallet.setVersion(0);
            walletMapper.insert(wallet);
        }
        
        return wallet;
    }

    private void createTransactionRecord(Long userId, Long orderId, Integer type, 
            BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter,
            String paymentMethod, String paymentNo, String remark) {
        TransactionRecord record = new TransactionRecord();
        record.setTransactionNo(SnowflakeIdGenerator.generateOrderNo("TX"));
        record.setUserId(userId);
        record.setOrderId(orderId);
        record.setType(type);
        record.setAmount(amount);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(balanceAfter);
        record.setPaymentMethod(paymentMethod);
        record.setPaymentNo(paymentNo);
        record.setStatus(1);
        record.setRemark(remark);
        
        transactionRecordMapper.insert(record);
    }

    private TransactionRecordVO convertToVO(TransactionRecord record) {
        TransactionRecordVO vo = new TransactionRecordVO();
        BeanUtil.copyProperties(record, vo);
        
        TransactionTypeEnum typeEnum = TransactionTypeEnum.values()[record.getType() - 1];
        if (typeEnum != null) {
            vo.setTypeDesc(typeEnum.getDesc());
        }
        
        return vo;
    }
}
