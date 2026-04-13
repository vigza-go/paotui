package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "提现申请")
public class WithdrawApplyDTO {

    @Schema(description = "提现金额")
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "1.00", message = "最低提现金额为1元")
    @DecimalMax(value = "5000.00", message = "单次提现金额不能超过5000元")
    private BigDecimal amount;

    @Schema(description = "真实姓名")
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Schema(description = "账户类型: 1-微信 2-支付宝 3-银行卡")
    @NotNull(message = "账户类型不能为空")
    private Integer accountType;

    @Schema(description = "账号")
    @NotBlank(message = "账号不能为空")
    private String accountNo;

    @Schema(description = "开户行(银行卡)")
    private String bankName;
}
