package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("withdraw_apply")
public class WithdrawApply extends BaseEntity {

    private String applyNo;

    private Long userId;

    private BigDecimal amount;

    private String realName;

    private Integer accountType;

    private String accountNo;

    private String bankName;

    private Integer status;

    private String rejectReason;

    private Long auditorId;

    private LocalDateTime auditTime;

    private LocalDateTime transferTime;

    private String transferNo;

    private String remark;
}
