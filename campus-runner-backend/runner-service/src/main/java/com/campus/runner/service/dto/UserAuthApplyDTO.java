package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "用户认证申请DTO")
public class UserAuthApplyDTO {

    @NotBlank(message = "学号/工号不能为空")
    @Schema(description = "学号/工号")
    private String userNo;

    @NotBlank(message = "真实姓名不能为空")
    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "学院")
    private String college;

    @Schema(description = "专业")
    private String major;

    @Schema(description = "年级")
    private String grade;

    @Schema(description = "班级")
    private String className;

    @Email(message = "邮箱格式不正确")
    @Schema(description = "教育邮箱")
    private String eduEmail;

    @Schema(description = "身份证正面照URL")
    private String idCardFront;

    @Schema(description = "身份证背面照URL")
    private String idCardBack;

    @Schema(description = "学生证照片URL")
    private String studentCard;
}
