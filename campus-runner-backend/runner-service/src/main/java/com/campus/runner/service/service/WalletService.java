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

    /**
     * 根据外部订单号充值（用于支付回调）
     * @param orderNo 外部订单号
     * @param amount 充值金额
     * @param paymentMethod 支付方式
     * @param transactionId 第三方交易号
     */
    void rechargeByOrderNo(String orderNo, BigDecimal amount, String paymentMethod, String transactionId);

    /**
     * 处理提现审核通过 - 扣除冻结金额
     * @param userId 用户ID
     * @param amount 提现金额
     * @param applyId 提现申请ID
     */
    void processWithdrawApprove(Long userId, BigDecimal amount, Long applyId);

    /**
     * 处理提现审核拒绝 - 解冻金额
     * @param userId 用户ID
     * @param amount 提现金额
     * @param applyId 提现申请ID
     */
    void processWithdrawReject(Long userId, BigDecimal amount, Long applyId);
}
