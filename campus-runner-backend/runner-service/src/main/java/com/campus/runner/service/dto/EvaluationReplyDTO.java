package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "评价回复请求")
public class EvaluationReplyDTO {

    @Schema(description = "评价ID")
    @NotNull(message = "评价ID不能为空")
    private Long evaluationId;

    @Schema(description = "回复内容")
    @NotNull(message = "回复内容不能为空")
    @Size(max = 200, message = "回复内容不能超过200个字符")
    private String replyContent;
}