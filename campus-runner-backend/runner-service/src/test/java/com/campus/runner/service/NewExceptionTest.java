package com.campus.runner.service;

import com.campus.runner.common.exception.AuthException;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.exception.OrderException;
import com.campus.runner.common.exception.WalletException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NewExceptionTest {

    @Test
    void testBusinessException() {
        BusinessException ex = new BusinessException("测试业务异常");
        assertEquals(500, ex.getCode());
        assertEquals("测试业务异常", ex.getMessage());
        
        BusinessException ex2 = new BusinessException(400, "自定义错误码");
        assertEquals(400, ex2.getCode());
        assertEquals("自定义错误码", ex2.getMessage());
    }

    @Test
    void testAuthException() {
        AuthException ex = new AuthException("认证失败");
        assertEquals(401, ex.getCode());
        assertEquals("认证失败", ex.getMessage());
        
        AuthException unauthorized = AuthException.unauthorized();
        assertEquals(401, unauthorized.getCode());
        assertEquals("未登录或token已过期", unauthorized.getMessage());
        
        AuthException tokenExpired = AuthException.tokenExpired();
        assertEquals(401, tokenExpired.getCode());
        assertEquals("登录已过期，请重新登录", tokenExpired.getMessage());
        
        AuthException tokenInvalid = AuthException.tokenInvalid();
        assertEquals(401, tokenInvalid.getCode());
        assertEquals("无效的登录凭证", tokenInvalid.getMessage());
        
        AuthException notVerified = AuthException.notVerified();
        assertEquals(401, notVerified.getCode());
        assertEquals("账号未完成身份认证", notVerified.getMessage());
    }

    @Test
    void testOrderException() {
        OrderException ex = new OrderException("订单异常");
        assertEquals(400, ex.getCode());
        assertEquals("订单异常", ex.getMessage());
        
        OrderException notFound = OrderException.notFound();
        assertEquals("订单不存在", notFound.getMessage());
        
        OrderException alreadyAccepted = OrderException.alreadyAccepted();
        assertEquals("该订单已被接单", alreadyAccepted.getMessage());
        
        OrderException cannotAcceptOwn = OrderException.cannotAcceptOwn();
        assertEquals("不能接自己发布的订单", cannotAcceptOwn.getMessage());
        
        OrderException statusError = OrderException.statusError();
        assertEquals("订单状态不正确", statusError.getMessage());
        
        OrderException alreadyCompleted = OrderException.alreadyCompleted();
        assertEquals("订单已完成", alreadyCompleted.getMessage());
        
        OrderException alreadyCancelled = OrderException.alreadyCancelled();
        assertEquals("订单已取消", alreadyCancelled.getMessage());
        
        OrderException cannotCancel = OrderException.cannotCancel();
        assertEquals("当前状态无法取消订单", cannotCancel.getMessage());
        
        OrderException timeout = OrderException.timeout();
        assertEquals("订单已超时", timeout.getMessage());
        
        OrderException noPermission = OrderException.noPermission();
        assertEquals("无权操作此订单", noPermission.getMessage());
    }

    @Test
    void testWalletException() {
        WalletException ex = new WalletException("钱包异常");
        assertEquals(400, ex.getCode());
        assertEquals("钱包异常", ex.getMessage());
        
        WalletException balanceNotEnough = WalletException.balanceNotEnough();
        assertEquals("余额不足", balanceNotEnough.getMessage());
        
        WalletException withdrawLimitExceeded = WalletException.withdrawLimitExceeded();
        assertEquals("超出单日提现限额", withdrawLimitExceeded.getMessage());
        
        WalletException withdrawAmountTooSmall = WalletException.withdrawAmountTooSmall();
        assertEquals("提现金额不能小于1元", withdrawAmountTooSmall.getMessage());
        
        WalletException withdrawAmountTooLarge = WalletException.withdrawAmountTooLarge();
        assertEquals("单次提现金额不能超过5000元", withdrawAmountTooLarge.getMessage());
        
        WalletException withdrawProcessing = WalletException.withdrawProcessing();
        assertEquals("有提现申请正在处理中", withdrawProcessing.getMessage());
        
        WalletException walletNotFound = WalletException.walletNotFound();
        assertEquals("钱包不存在", walletNotFound.getMessage());
        
        WalletException passwordIncorrect = WalletException.passwordIncorrect();
        assertEquals("支付密码错误", passwordIncorrect.getMessage());
        
        WalletException passwordNotSet = WalletException.passwordNotSet();
        assertEquals("请先设置支付密码", passwordNotSet.getMessage());
    }
}
