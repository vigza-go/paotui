package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_message")
public class ChatMessage extends BaseEntity {

    private String messageNo;

    private Long sessionId;

    private Long orderId;

    private Long senderId;

    private Long receiverId;

    private Integer type;

    private String content;

    private String mediaUrl;

    private Integer isRead;

    private LocalDateTime readTime;
}
