package com.campus.runner.common.enums;

import lombok.Getter;

@Getter
public enum UserTypeEnum {
    STUDENT(1, "学生"),
    TEACHER(2, "教职工");

    private final Integer code;
    private final String desc;

    UserTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static UserTypeEnum getByCode(Integer code) {
        for (UserTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
