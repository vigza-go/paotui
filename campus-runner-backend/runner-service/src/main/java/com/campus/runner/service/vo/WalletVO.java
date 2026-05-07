package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "钱包信息")
public class WalletVO {

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "冻结金额")
    private BigDecimal frozenAmount;

    @Schema(description = "累计收入")
    private BigDecimal totalIncome;

    @Schema(description = "累计提现")
    private BigDecimal totalWithdraw;
}
