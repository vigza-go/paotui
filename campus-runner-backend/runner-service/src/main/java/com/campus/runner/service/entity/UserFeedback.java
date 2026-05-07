package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_feedback")
public class UserFeedback extends BaseEntity {

    private Long userId;

    private Integer type;

    private String content;

    private String images;

    private String contact;

    private Integer status;

    private String reply;

    private String replyTime;
}
