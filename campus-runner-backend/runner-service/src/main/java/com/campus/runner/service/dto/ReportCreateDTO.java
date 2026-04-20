package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "举报创建DTO")
public class ReportCreateDTO {

    @Schema(description = "订单ID")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "被举报人ID")
    @NotNull(message = "被举报人ID不能为空")
    private Long reportedId;

    @Schema(description = "举报类型: 1-虚假订单, 2-恶意取消, 3-服务态度差, 4-物品损坏, 5-其他")
    @NotNull(message = "举报类型不能为空")
    private Integer type;

    @Schema(description = "举报原因")
    private String reason;

    @Schema(description = "详细描述")
    private String description;

    @Schema(description = "图片凭证")
    private List<String> images;
}
