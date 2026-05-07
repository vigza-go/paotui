package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "评价请求")
public class EvaluationDTO {

    @Schema(description = "订单ID")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "被评价人ID")
    @NotNull(message = "被评价人不能为空")
    private Long evaluatedId;

    @Schema(description = "综合评分(1-5)")
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer score;

    @Schema(description = "速度评分(1-5)")
    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer speedScore;

    @Schema(description = "态度评分(1-5)")
    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer attitudeScore;

    @Schema(description = "质量评分(1-5)")
    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer qualityScore;

    @Schema(description = "评价标签")
    @Size(max = 5, message = "评价标签不能超过5个")
    private List<String> tags;

    @Schema(description = "评价内容")
    @Size(max = 200, message = "评价内容不能超过200个字符")
    private String content;

    @Schema(description = "评价图片")
    @Size(max = 5, message = "评价图片不能超过5张")
    private List<String> images;

    @Schema(description = "是否匿名: 0-否 1-是")
    private Integer isAnonymous;
}
