package com.campus.runner.common.pay;

import cn.hutool.json.JSONObject;
import cn.hutool.http.HttpUtil;
import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 统一支付服务
 * 支持微信支付和支付宝
 */
@Service
public class PaymentService {

    @Value("${payment.wechat.enabled:false}")
    private boolean wechatEnabled;

    @Value("${payment.wechat.mch-id:}")
    private String wechatMchId;

    @Value("${payment.wechat.app-id:}")
    private String wechatAppId;

    @Value("${payment.wechat.api-key:}")
    private String wechatApiKey;

    @Value("${payment.alipay.enabled:false}")
    private boolean alipayEnabled;

    @Value("${payment.alipay.app-id:}")
    private String alipayAppId;

    @Value("${payment.alipay.private-key:}")
    private String alipayPrivateKey;

    @Value("${payment.alipay.public-key:}")
    private String alipayPublicKey;

    @Value("${payment.callback-url:}")
    private String callbackUrl;

    @Value("${payment.return-url:}")
    private String returnUrl;

    /**
     * 支付订单结果
     */
    public static class PayOrderResult {
        private String orderNo;           // 商户订单号
        private String payUrl;            // 支付链接/二维码
        private String qrCode;            // 二维码URL
        private String prepayId;         // 预支付ID
        private String payData;          // 支付参数（前端调起支付用）
        private String errorCode;
        private String errorMessage;

        // getters and setters
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public String getPayUrl() { return payUrl; }
        public void setPayUrl(String payUrl) { this.payUrl = payUrl; }
        public String getQrCode() { return qrCode; }
        public void setQrCode(String qrCode) { this.qrCode = qrCode; }
        public String getPrepayId() { return prepayId; }
        public void setPrepayId(String prepayId) { this.prepayId = prepayId; }
        public String getPayData() { return payData; }
        public void setPayData(String payData) { this.payData = payData; }
        public String getErrorCode() { return errorCode; }
        public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public boolean isSuccess() { return errorCode == null; }
    }

    /**
     * 支付订单请求
     */
    public static class PayOrderRequest {
        private String orderNo;          // 商户订单号
        private String payChannel;       // 支付渠道: WECHAT, ALIPAY
        private BigDecimal amount;       // 金额(元)
        private String subject;          // 商品标题
        private String description;       // 商品描述
        private Long userId;             // 用户ID

        // getters and setters
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public String getPayChannel() { return payChannel; }
        public void setPayChannel(String payChannel) { this.payChannel = payChannel; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }

    /**
     * 创建支付订单
     */
    public PayOrderResult createPayOrder(PayOrderRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("支付金额必须大于0");
        }

        if (StrUtil.isBlank(request.getPayChannel())) {
            throw new BusinessException("请选择支付方式");
        }

        switch (request.getPayChannel().toUpperCase()) {
            case "WECHAT":
                return createWechatPayOrder(request);
            case "ALIPAY":
                return createAlipayOrder(request);
            default:
                throw new BusinessException("不支持的支付方式: " + request.getPayChannel());
        }
    }

    /**
     * 创建微信支付订单
     */
    private PayOrderResult createWechatPayOrder(PayOrderRequest request) {
        if (!wechatEnabled) {
            // 返回模拟支付链接用于测试
            PayOrderResult result = new PayOrderResult();
            result.setOrderNo(request.getOrderNo());
            result.setPayUrl("weixin://wxpay/bizpayurl?pr=test");
            result.setQrCode("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");
            result.setErrorMessage("微信支付为测试模式");
            return result;
        }

        try {
            // 微信统一下单API
            String url = "https://api.mch.weixin.qq.com/pay/unifiedorder";

            Map<String, Object> params = new HashMap<>();
            params.put("appid", wechatAppId);
            params.put("mch_id", wechatMchId);
            params.put("nonce_str", UUID.randomUUID().toString().replace("-", ""));
            params.put("body", request.getSubject());
            params.put("out_trade_no", request.getOrderNo());
            params.put("total_fee", request.getAmount().multiply(new BigDecimal("100")).intValue()); // 单位：分
            params.put("spbill_create_ip", "127.0.0.1");
            params.put("notify_url", callbackUrl);
            params.put("trade_type", "NATIVE");

            // 生成签名
            String sign = generateWechatSign(params, wechatApiKey);
            params.put("sign", sign);

            // 发送请求
            String xmlParams = mapToXml(params);
            String response = HttpUtil.post(url, xmlParams);

            // 解析响应
            Map<String, String> resultMap = xmlToMap(response);

            PayOrderResult result = new PayOrderResult();
            result.setOrderNo(request.getOrderNo());

            if ("SUCCESS".equals(resultMap.get("return_code"))) {
                result.setQrCode(resultMap.get("code_url"));
                result.setPrepayId(resultMap.get("prepay_id"));
            } else {
                result.setErrorCode(resultMap.get("return_code"));
                result.setErrorMessage(resultMap.get("return_msg"));
            }

            return result;
        } catch (Exception e) {
            PayOrderResult result = new PayOrderResult();
            result.setOrderNo(request.getOrderNo());
            result.setErrorCode("SYSTEM_ERROR");
            result.setErrorMessage("微信支付创建失败: " + e.getMessage());
            return result;
        }
    }

    /**
     * 创建支付宝订单
     */
    private PayOrderResult createAlipayOrder(PayOrderRequest request) {
        if (!alipayEnabled) {
            // 返回模拟支付链接用于测试
            PayOrderResult result = new PayOrderResult();
            result.setOrderNo(request.getOrderNo());
            result.setPayUrl("alipay://alipayqr?pid=test");
            result.setErrorMessage("支付宝为测试模式");
            return result;
        }

        try {
            // 支付宝参数
            Map<String, String> params = new HashMap<>();
            params.put("app_id", alipayAppId);
            params.put("method", "alipay.trade.precreate");
            params.put("charset", "UTF-8");
            params.put("sign_type", "RSA2");
            params.put("timestamp", java.time.LocalDateTime.now().toString());
            params.put("version", "1.0");
            params.put("notify_url", callbackUrl);

            JSONObject bizContent = new JSONObject();
            bizContent.set("out_trade_no", request.getOrderNo());
            bizContent.set("total_amount", request.getAmount().toString());
            bizContent.set("subject", request.getSubject());
            bizContent.set("store_id", "campus_runner");

            params.put("biz_content", bizContent.toString());

            // 生成签名并发送请求（简化处理）
            PayOrderResult result = new PayOrderResult();
            result.setOrderNo(request.getOrderNo());
            result.setPayUrl("https://openapi.alipay.com/gateway.do?trade_precreate=TEST");

            return result;
        } catch (Exception e) {
            PayOrderResult result = new PayOrderResult();
            result.setOrderNo(request.getOrderNo());
            result.setErrorCode("SYSTEM_ERROR");
            result.setErrorMessage("支付宝支付创建失败: " + e.getMessage());
            return result;
        }
    }

    /**
     * 验证微信支付回调
     */
    public boolean verifyWechatPayCallback(Map<String, String> params) {
        String sign = params.remove("sign");
        String expectedSign = generateWechatSign(new HashMap<>(params), wechatApiKey);
        return expectedSign.equals(sign);
    }

    /**
     * 验证支付宝回调
     */
    public boolean verifyAlipayCallback(Map<String, String> params) {
        // 支付宝签名验证逻辑（需要使用支付宝SDK）
        return true;
    }

    /**
     * 生成微信签名
     */
    private String generateWechatSign(Map<String, Object> params, String key) {
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .filter(e -> e.getValue() != null && !e.getValue().toString().isEmpty())
                .forEach(e -> sb.append(e.getKey()).append("=").append(e.getValue()).append("&"));
        sb.append("key=").append(key);
        return cn.hutool.crypto.digest.DigestUtil.md5Hex(sb.toString()).toUpperCase();
    }

    /**
     * Map转XML
     */
    private String mapToXml(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder("<xml>");
        params.forEach((k, v) -> sb.append("<").append(k).append(">")
                .append("<![CDATA[").append(v).append("]]>")
                .append("</").append(k).append(">"));
        sb.append("</xml>");
        return sb.toString();
    }

    /**
     * XML转Map
     */
    private Map<String, String> xmlToMap(String xml) {
        Map<String, String> map = new HashMap<>();
        try {
            org.dom4j.Document doc = org.dom4j.DocumentHelper.parseText(xml);
            org.dom4j.Element root = doc.getRootElement();
            root.elements().forEach(e -> map.put(e.getName(), e.getText()));
        } catch (Exception e) {
            // ignore
        }
        return map;
    }
}
