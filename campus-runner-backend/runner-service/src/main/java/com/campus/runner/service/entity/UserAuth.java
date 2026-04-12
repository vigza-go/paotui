package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_auth")
public class UserAuth extends BaseEntity {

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

    private String rejectReason;

    private Long auditorId;

    private java.time.LocalDateTime auditTime;
}
