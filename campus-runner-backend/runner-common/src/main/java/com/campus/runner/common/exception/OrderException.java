package com.campus.runner.common.exception;

public class OrderException extends BusinessException {
    public OrderException(String message) {
        super(400, message);
    }
    
    public OrderException(Integer code, String message) {
        super(code, message);
    }
    
    public static OrderException notFound() {
        return new OrderException("订单不存在");
    }
    
    public static OrderException alreadyAccepted() {
        return new OrderException("该订单已被接单");
    }
    
    public static OrderException cannotAcceptOwn() {
        return new OrderException("不能接自己发布的订单");
    }
    
    public static OrderException statusError() {
        return new OrderException("订单状态不正确");
    }
    
    public static OrderException alreadyCompleted() {
        return new OrderException("订单已完成");
    }
    
    public static OrderException alreadyCancelled() {
        return new OrderException("订单已取消");
    }
    
    public static OrderException cannotCancel() {
        return new OrderException("当前状态无法取消订单");
    }
    
    public static OrderException timeout() {
        return new OrderException("订单已超时");
    }
    
    public static OrderException noPermission() {
        return new OrderException("无权操作此订单");
    }
}
