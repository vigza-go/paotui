package com.campus.runner.common.exception;

public class WalletException extends BusinessException {
    public WalletException(String message) {
        super(400, message);
    }
    
    public static WalletException balanceNotEnough() {
        return new WalletException("余额不足");
    }
    
    public static WalletException withdrawLimitExceeded() {
        return new WalletException("超出单日提现限额");
    }
    
    public static WalletException withdrawAmountTooSmall() {
        return new WalletException("提现金额不能小于1元");
    }
    
    public static WalletException withdrawAmountTooLarge() {
        return new WalletException("单次提现金额不能超过5000元");
    }
    
    public static WalletException withdrawProcessing() {
        return new WalletException("有提现申请正在处理中");
    }
    
    public static WalletException walletNotFound() {
        return new WalletException("钱包不存在");
    }
    
    public static WalletException passwordIncorrect() {
        return new WalletException("支付密码错误");
    }
    
    public static WalletException passwordNotSet() {
        return new WalletException("请先设置支付密码");
    }
}
