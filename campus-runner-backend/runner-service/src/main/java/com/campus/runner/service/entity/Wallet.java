package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet")
public class Wallet extends BaseEntity {

    private Long userId;

    private BigDecimal balance;

    private BigDecimal frozenAmount;

    private BigDecimal totalIncome;

    private BigDecimal totalWithdraw;

    @Version
    private Integer version;
}
