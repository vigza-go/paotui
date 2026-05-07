package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_session")
public class ChatSession extends BaseEntity {

    private String sessionNo;

    private Long orderId;

    private Long user1Id;

    private Long user2Id;

    private String lastMessage;

    private java.time.LocalDateTime lastMessageTime;

    private Integer user1Unread;

    private Integer user2Unread;

    private Integer status;
}
