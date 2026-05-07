package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "登录请求")
public class LoginDTO {

    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "密码")
    @Size(min = 6, max = 20, message = "密码长度为6-20个字符")
    private String password;

    @Schema(description = "验证码")
    @Size(min = 4, max = 6, message = "验证码长度为4-6位")
    private String code;

    @Schema(description = "登录类型: password/code/wechat")
    @NotBlank(message = "登录类型不能为空")
    private String loginType;

    @Schema(description = "微信授权码")
    private String wechatCode;
}
