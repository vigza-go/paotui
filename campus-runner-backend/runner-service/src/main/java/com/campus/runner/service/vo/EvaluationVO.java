package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "评价信息")
public class EvaluationVO {

    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "评价人ID")
    private Long evaluatorId;

    @Schema(description = "评价人昵称")
    private String evaluatorNickname;

    @Schema(description = "评价人头像")
    private String evaluatorAvatar;

    @Schema(description = "被评价人ID")
    private Long evaluatedId;

    @Schema(description = "被评价人昵称")
    private String evaluatedNickname;

    @Schema(description = "评分")
    private Integer score;

    @Schema(description = "速度评分")
    private Integer speedScore;

    @Schema(description = "态度评分")
    private Integer attitudeScore;

    @Schema(description = "质量评分")
    private Integer qualityScore;

    @Schema(description = "评价标签")
    private List<String> tags;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "评价图片")
    private List<String> images;

    @Schema(description = "是否匿名")
    private Integer isAnonymous;

    @Schema(description = "评价时间")
    private LocalDateTime createTime;
}
