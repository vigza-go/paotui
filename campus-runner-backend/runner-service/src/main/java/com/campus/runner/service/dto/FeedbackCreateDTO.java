package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "用户反馈DTO")
public class FeedbackCreateDTO {

    @Schema(description = "反馈类型: 1-功能建议, 2-问题反馈, 3-投诉, 4-其他")
    @NotNull(message = "反馈类型不能为空")
    private Integer type;

    @Schema(description = "反馈内容")
    @NotBlank(message = "反馈内容不能为空")
    private String content;

    @Schema(description = "图片凭证")
    private List<String> images;

    @Schema(description = "联系方式")
    private String contact;
}
