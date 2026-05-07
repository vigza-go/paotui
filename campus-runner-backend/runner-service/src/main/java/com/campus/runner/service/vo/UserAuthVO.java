package com.campus.runner.service.vo;

import com.campus.runner.common.enums.AuthStatusEnum;
import lombok.Data;

@Data
public class UserAuthVO {

    private Long id;

    private Long userId;

    private String userNo;

    private String realName;

    private String idCard;

    private String college;

    private String major;

    private String grade;

    private String className;

    private String eduEmail;

    private String idCardFront;

    private String idCardBack;

    private String studentCard;

    private Integer authStatus;

    private String authStatusDesc;

    private String rejectReason;

    private String auditorName;

    private java.time.LocalDateTime auditTime;

    private java.time.LocalDateTime createTime;
}
