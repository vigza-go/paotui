package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.WithdrawApplyDTO;
import com.campus.runner.service.entity.Wallet;
import com.campus.runner.service.vo.TransactionRecordVO;
import com.campus.runner.service.vo.WalletVO;

import java.math.BigDecimal;

public interface WalletService extends IService<Wallet> {

    WalletVO getWalletInfo(Long userId);

    void recharge(Long userId, BigDecimal amount, String paymentMethod);

    void freeze(Long userId, BigDecimal amount);

    void unfreeze(Long userId, BigDecimal amount);

    void deduct(Long userId, BigDecimal amount, Long orderId, String remark);

    void income(Long userId, BigDecimal amount, Long orderId, String remark);

    void applyWithdraw(Long userId, WithdrawApplyDTO applyDTO);

    Page<TransactionRecordVO> getTransactionRecords(Long userId, Integer type, Integer pageNum, Integer pageSize);
}
