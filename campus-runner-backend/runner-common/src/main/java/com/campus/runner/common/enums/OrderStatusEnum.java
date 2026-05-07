package com.campus.runner.common.enums;

import lombok.Getter;

@Getter
public enum OrderStatusEnum {
    PENDING(0, "待接单"),
    ACCEPTED(1, "已接单"),
    IN_PROGRESS(2, "执行中"),
    WAITING_CONFIRM(3, "待确认"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消"),
    APPEALING(6, "申诉中");

    private final Integer code;
    private final String desc;

    OrderStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatusEnum getByCode(Integer code) {
        for (OrderStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        OrderStatusEnum status = getByCode(code);
        return status != null ? status.getDesc() : "";
    }
}
