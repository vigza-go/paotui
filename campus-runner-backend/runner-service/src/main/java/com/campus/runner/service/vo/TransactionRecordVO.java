package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "交易记录")
public class TransactionRecordVO {

    @Schema(description = "交易流水号")
    private String transactionNo;

    @Schema(description = "交易类型: 1-充值 2-支付 3-收入 4-提现 5-退款")
    private Integer type;

    @Schema(description = "交易类型描述")
    private String typeDesc;

    @Schema(description = "交易金额")
    private BigDecimal amount;

    @Schema(description = "状态: 0-处理中 1-成功 2-失败")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "交易时间")
    private LocalDateTime createTime;
}
