package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "任务查询条件")
public class TaskQueryDTO {

    @Schema(description = "任务类型ID")
    private Long categoryId;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "最小赏金")
    private BigDecimal minReward;

    @Schema(description = "最大赏金")
    private BigDecimal maxReward;

    @Schema(description = "用户经度")
    private BigDecimal longitude;

    @Schema(description = "用户纬度")
    private BigDecimal latitude;

    @Schema(description = "距离范围(米)")
    private Integer distance;

    @Schema(description = "排序字段: reward/distance/time")
    private String sortBy;

    @Schema(description = "排序方式: asc/desc")
    private String sortOrder;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页数量")
    private Integer pageSize = 10;
}