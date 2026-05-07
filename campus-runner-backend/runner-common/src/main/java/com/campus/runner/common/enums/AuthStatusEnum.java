package com.campus.runner.common.enums;

import lombok.Getter;

@Getter
public enum AuthStatusEnum {
    NOT_AUTH(0, "未认证"),
    AUTHING(1, "认证中"),
    AUTHED(2, "已认证"),
    AUTH_FAILED(3, "认证失败");

    private final Integer code;
    private final String desc;

    AuthStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AuthStatusEnum getByCode(Integer code) {
        for (AuthStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public static String getDescByCode(Integer code) {
        AuthStatusEnum status = getByCode(code);
        return status != null ? status.getDesc() : "";
    }
}
