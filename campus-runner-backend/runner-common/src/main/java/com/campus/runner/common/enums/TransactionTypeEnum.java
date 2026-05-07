package com.campus.runner.common.enums;

import lombok.Getter;

@Getter
public enum TransactionTypeEnum {
    RECHARGE(1, "充值"),
    PAY(2, "支付"),
    INCOME(3, "收入"),
    WITHDRAW(4, "提现"),
    REFUND(5, "退款");

    private final Integer code;
    private final String desc;

    TransactionTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TransactionTypeEnum getByCode(Integer code) {
        for (TransactionTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        TransactionTypeEnum type = getByCode(code);
        return type != null ? type.getDesc() : "";
    }
}
