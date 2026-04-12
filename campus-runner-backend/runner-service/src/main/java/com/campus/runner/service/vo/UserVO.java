package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "用户信息")
public class UserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "学号/工号")
    private String userNo;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "用户类型: 1-学生 2-教职工")
    private Integer userType;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "认证状态")
    private Integer authStatus;

    @Schema(description = "信用分")
    private Integer creditScore;

    @Schema(description = "信用等级")
    private Integer creditLevel;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;
}
