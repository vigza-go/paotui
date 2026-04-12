package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("transaction_record")
public class TransactionRecord extends BaseEntity {

    private String transactionNo;

    private Long userId;

    private Long orderId;

    private Integer type;

    private BigDecimal amount;

    private BigDecimal balanceBefore;

    private BigDecimal balanceAfter;

    private String paymentMethod;

    private String paymentNo;

    private Integer status;

    private String remark;
}
