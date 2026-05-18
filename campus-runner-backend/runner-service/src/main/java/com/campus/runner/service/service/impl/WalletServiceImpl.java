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
import com.campus.runner.service.service.NotificationService;
import com.campus.runner.service.vo.TransactionRecordVO;
import com.campus.runner.service.vo.WalletVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletServiceImpl.class);

    @Autowired
    private WalletMapper walletMapper;

    @Autowired
    private TransactionRecordMapper transactionRecordMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private WithdrawApplyMapper withdrawApplyMapper;

    @Autowired
    private NotificationService notificationService;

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

        BigDecimal balanceBefore = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        BigDecimal balanceAfter = balanceBefore.add(amount);

        wallet.setBalance(balanceAfter);
        jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, frozen_amount = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                wallet.getBalance(), wallet.getFrozenAmount(), wallet.getId()
        );

        createTransactionRecord(userId, null, TransactionTypeEnum.RECHARGE.getCode(),
                amount, balanceBefore, balanceAfter, paymentMethod, null, "充值");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(Long userId, BigDecimal amount) {
        Wallet wallet = getWalletByUserId(userId);

        BigDecimal balance = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }

        wallet.setBalance(balance.subtract(amount));
        wallet.setFrozenAmount((wallet.getFrozenAmount() != null ? wallet.getFrozenAmount() : BigDecimal.ZERO).add(amount));

        jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, frozen_amount = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                wallet.getBalance(), wallet.getFrozenAmount(), wallet.getId()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreeze(Long userId, BigDecimal amount) {
        Wallet wallet = getWalletByUserId(userId);

        BigDecimal frozenAmount = wallet.getFrozenAmount() != null ? wallet.getFrozenAmount() : BigDecimal.ZERO;
        if (frozenAmount.compareTo(amount) < 0) {
            throw new BusinessException("冻结金额不足");
        }

        wallet.setFrozenAmount(frozenAmount.subtract(amount));
        wallet.setBalance((wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO).add(amount));

        jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, frozen_amount = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                wallet.getBalance(), wallet.getFrozenAmount(), wallet.getId()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deduct(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = getWalletByUserId(userId);

        BigDecimal balance = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }

        BigDecimal balanceBefore = balance;
        BigDecimal balanceAfter = balanceBefore.subtract(amount);

        jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                balanceAfter, wallet.getId()
        );

        createTransactionRecord(userId, orderId, TransactionTypeEnum.PAY.getCode(),
                amount, balanceBefore, balanceAfter, "balance", null, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void income(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = getWalletByUserId(userId);

        BigDecimal balanceBefore = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        BigDecimal balanceAfter = balanceBefore.add(amount);

        jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, total_income = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                balanceAfter,
                (wallet.getTotalIncome() != null ? wallet.getTotalIncome() : BigDecimal.ZERO).add(amount),
                wallet.getId()
        );

        createTransactionRecord(userId, orderId, TransactionTypeEnum.INCOME.getCode(),
                amount, balanceBefore, balanceAfter, "balance", null, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(Long userId, WithdrawApplyDTO applyDTO) {
        // 冻结金额（从余额转入冻结）
        freeze(userId, applyDTO.getAmount());

        WithdrawApply apply = new WithdrawApply();
        BeanUtil.copyProperties(applyDTO, apply);
        apply.setApplyNo(SnowflakeIdGenerator.generateOrderNo("WD"));
        apply.setUserId(userId);
        apply.setStatus(0);

        withdrawApplyMapper.insert(apply);

        // 记录交易（提现申请不改变余额，只改变冻结金额）
        Wallet wallet = getWalletByUserId(userId);
        createTransactionRecord(userId, null, TransactionTypeEnum.WITHDRAW.getCode(),
                applyDTO.getAmount(), wallet.getBalance(), wallet.getBalance(), null, null, "提现申请冻结");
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rechargeByOrderNo(String orderNo, BigDecimal amount, String paymentMethod, String transactionId) {
        log.info("rechargeByOrderNo called: orderNo={}, amount={}, paymentMethod={}", orderNo, amount, paymentMethod);
        // 查找是否已有该订单号的充值记录（防止重复充值）
        TransactionRecord existingRecord = transactionRecordMapper.selectOne(
                new LambdaQueryWrapper<TransactionRecord>()
                        .eq(TransactionRecord::getTransactionNo, orderNo)
                        .eq(TransactionRecord::getType, TransactionTypeEnum.RECHARGE.getCode())
        );

        if (existingRecord != null) {
            log.info("rechargeByOrderNo: idempotency hit, skipping");
            return;
        }

        // 通过订单号找到用户ID（需要存储充值申请记录）
        // 这里简化处理，假设订单号格式为 RC + userId + 时间戳
        // 实际项目中应该用独立的充值记录表
        Long userId = extractUserIdFromOrderNo(orderNo);
        log.info("rechargeByOrderNo: extracted userId={}", userId);
        if (userId == null) {
            log.error("rechargeByOrderNo: failed to extract userId from orderNo={}", orderNo);
            throw new BusinessException("无效的充值订单");
        }

        Wallet wallet = getWalletByUserId(userId);
        log.info("rechargeByOrderNo: wallet id={}, balance={}", wallet.getId(), wallet.getBalance());

        BigDecimal balanceBefore = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        BigDecimal balanceAfter = balanceBefore.add(amount);
        log.info("rechargeByOrderNo: balanceBefore={}, balanceAfter={}", balanceBefore, balanceAfter);

        wallet.setBalance(balanceAfter);
        log.info("rechargeByOrderNo: wallet.id={}, balance={}", wallet.getId(), wallet.getBalance());
        int rows = jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, frozen_amount = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                wallet.getBalance(), wallet.getFrozenAmount(), wallet.getId()
        );
        log.info("rechargeByOrderNo: jdbc update rows={}", rows);

        createTransactionRecord(userId, null, TransactionTypeEnum.RECHARGE.getCode(),
                amount, balanceBefore, balanceAfter, paymentMethod, transactionId, "充值");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processWithdrawApprove(Long userId, BigDecimal amount, Long applyId) {
        Wallet wallet = getWalletByUserId(userId);

        // 扣除冻结金额
        if (wallet.getFrozenAmount().compareTo(amount) < 0) {
            throw new BusinessException("冻结金额不足");
        }

        BigDecimal frozenBefore = wallet.getFrozenAmount();
        BigDecimal frozenAfter = frozenBefore.subtract(amount);

        wallet.setFrozenAmount(frozenAfter);

        jdbcTemplate.update(
                "UPDATE wallet SET frozen_amount = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                frozenAfter, wallet.getId()
        );

        // 记录交易
        createTransactionRecord(userId, null, TransactionTypeEnum.WITHDRAW.getCode(),
                amount, wallet.getBalance(), wallet.getBalance(), null, applyId != null ? applyId.toString() : null, "提现通过");

        // 通知用户：提现申请已通过
        notificationService.sendNotification(
                userId,
                4,
                "提现申请已通过",
                "您的提现金额" + amount + "元已到账，请注意查收",
                applyId != null ? String.valueOf(applyId) : null
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processWithdrawReject(Long userId, BigDecimal amount, Long applyId) {
        Wallet wallet = getWalletByUserId(userId);

        // 解冻金额：冻结金额减少，余额增加
        if (wallet.getFrozenAmount().compareTo(amount) < 0) {
            throw new BusinessException("冻结金额不足");
        }

        BigDecimal frozenBefore = wallet.getFrozenAmount();
        BigDecimal frozenAfter = frozenBefore.subtract(amount);

        BigDecimal balanceBefore = wallet.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);

        wallet.setFrozenAmount(frozenAfter);
        wallet.setBalance(balanceAfter);

        jdbcTemplate.update(
                "UPDATE wallet SET balance = ?, frozen_amount = ?, version = version + 1 WHERE id = ? AND deleted = 0",
                balanceAfter, frozenAfter, wallet.getId()
        );

        // 记录交易
        createTransactionRecord(userId, null, TransactionTypeEnum.WITHDRAW.getCode(),
                amount, balanceBefore, balanceAfter, null, applyId != null ? applyId.toString() : null, "提现拒绝");

        // 通知用户：提现申请被拒绝，金额已解冻
        notificationService.sendNotification(
                userId,
                4,
                "提现申请被拒绝",
                "您的提现金额" + amount + "元已解冻，请重新申请或联系客服",
                applyId != null ? String.valueOf(applyId) : null
        );
    }

    /**
     * 从订单号提取用户ID
     * 订单号格式：RC{timestamp}U{userId}
     */
    private Long extractUserIdFromOrderNo(String orderNo) {
        if (orderNo == null || !orderNo.startsWith("RC")) {
            return null;
        }
        try {
            // 格式：RC{timestamp}U{userId}，用'U'分隔符提取userId
            int uIndex = orderNo.lastIndexOf('U');
            if (uIndex > 2) {
                String userIdStr = orderNo.substring(uIndex + 1);
                return Long.parseLong(userIdStr);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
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

        TransactionTypeEnum typeEnum = TransactionTypeEnum.getByCode(record.getType());
        if (typeEnum != null) {
            vo.setTypeDesc(typeEnum.getDesc());
        }

        return vo;
    }
}
