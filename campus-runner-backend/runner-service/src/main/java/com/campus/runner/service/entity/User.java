package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class User extends BaseEntity {

    private String userNo;

    private String realName;

    private String nickname;

    private String avatar;

    private String phone;

    private String email;

    private String password;

    private Integer userType;

    private Integer gender;

    private Integer authStatus;

    private Integer creditScore;

    private Integer creditLevel;

    private Integer status;

    private String wechatOpenid;

    private String wechatUnionid;

    private LocalDateTime wechatBindTime;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;
}
