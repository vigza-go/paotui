package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.enums.TransactionTypeEnum;
import com.campus.runner.common.pay.PaymentService;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.entity.TransactionRecord;
import com.campus.runner.service.mapper.TransactionRecordMapper;
import com.campus.runner.service.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付控制器
 * 处理充值和支付相关请求
 */
@Tag(name = "支付管理", description = "支付、充值相关接口")
@RestController
@RequestMapping("/api/pay")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private TransactionRecordMapper transactionRecordMapper;

    @RequireLogin
    @Operation(summary = "创建充值订单")
    @PostMapping("/recharge")
    public Result<PaymentController.PayOrderVO> createRechargeOrder(
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("payChannel") String payChannel) {

        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            return Result.failed("用户未登录");
        }

        if (amount.compareTo(new BigDecimal("1")) < 0) {
            return Result.failed("充值金额最低1元");
        }

        // 生成充值订单号，格式：RC{timestamp}U{userId}
        String orderNo = "RC" + System.currentTimeMillis() + "U" + userId;

        // 创建支付订单
        PaymentService.PayOrderRequest request = new PaymentService.PayOrderRequest();
        request.setOrderNo(orderNo);
        request.setPayChannel(payChannel);
        request.setAmount(amount);
        request.setSubject("校园跑腿余额充值");
        request.setDescription("用户" + userId + "充值" + amount + "元");
        request.setUserId(userId);

        PaymentService.PayOrderResult payResult = paymentService.createPayOrder(request);
        log.info("recharge test mode check: errorMessage={}, isSuccess={}", payResult.getErrorMessage(), payResult.isSuccess());

        // 测试模式（支付网关未启用）：直接加余额（模拟支付成功）
        if (payResult.getErrorMessage() != null) {
            try {
                walletService.rechargeByOrderNo(orderNo, amount, payChannel, "test-" + System.currentTimeMillis());
            } catch (Exception e) {
                log.error("recharge test mode failed, marking transaction rollback", e);
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            }
        }

        PayOrderVO vo = new PayOrderVO();
        vo.setOrderNo(orderNo);
        vo.setPayUrl(payResult.getPayUrl());
        vo.setQrCode(payResult.getQrCode());
        vo.setTestMode(payResult.getErrorMessage() != null);

        return Result.success(vo);
    }

    @Operation(summary = "支付回调")
    @PostMapping("/callback/{channel}")
    public String payCallback(@PathVariable("channel") String channel,
                              @RequestBody Map<String, String> params) {

        if ("wechat".equals(channel)) {
            if (paymentService.verifyWechatPayCallback(params)) {
                String orderNo = params.get("out_trade_no");
                String transactionId = params.get("transaction_id");

                // 只有支付成功才处理
                if ("SUCCESS".equals(params.get("result_code"))) {
                    // 解析金额（分为单位）
                    int totalFee = Integer.parseInt(params.get("total_fee"));
                    BigDecimal amount = new BigDecimal(totalFee).divide(new BigDecimal("100"));

                    // 调用钱包服务充值
                    walletService.rechargeByOrderNo(orderNo, amount, "wechat", transactionId);
                }

                return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
            }
        } else if ("alipay".equals(channel)) {
            if (paymentService.verifyAlipayCallback(params)) {
                String orderNo = params.get("out_trade_no");
                String transactionId = params.get("trade_no");

                // 只有支付成功才处理
                if ("TRADE_SUCCESS".equals(params.get("trade_status"))) {
                    BigDecimal amount = new BigDecimal(params.get("total_amount"));

                    // 调用钱包服务充值
                    walletService.rechargeByOrderNo(orderNo, amount, "alipay", transactionId);
                }

                return "success";
            }
        }

        return "FAIL";
    }

    @RequireLogin
    @Operation(summary = "查询支付状态")
    @GetMapping("/status/{orderNo}")
    public Result<Boolean> queryPayStatus(@PathVariable("orderNo") String orderNo) {
        // 查询是否有对应的成功充值记录
        TransactionRecord existingRecord = transactionRecordMapper.selectOne(
                new LambdaQueryWrapper<TransactionRecord>()
                        .eq(TransactionRecord::getTransactionNo, orderNo)
                        .eq(TransactionRecord::getType, TransactionTypeEnum.RECHARGE.getCode())
        );
        return Result.success(existingRecord != null);
    }

    /**
     * 支付订单VO
     */
    public static class PayOrderVO {
        private String orderNo;
        private String payUrl;
        private String qrCode;
        private boolean testMode;

        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public String getPayUrl() { return payUrl; }
        public void setPayUrl(String payUrl) { this.payUrl = payUrl; }
        public String getQrCode() { return qrCode; }
        public void setQrCode(String qrCode) { this.qrCode = qrCode; }
        public boolean isTestMode() { return testMode; }
        public void setTestMode(boolean testMode) { this.testMode = testMode; }
    }
}
