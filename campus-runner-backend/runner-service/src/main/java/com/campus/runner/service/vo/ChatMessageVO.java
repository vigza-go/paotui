package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "聊天消息")
public class ChatMessageVO {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "消息编号")
    private String messageNo;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "发送者ID")
    private Long senderId;

    @Schema(description = "发送者昵称")
    private String senderNickname;

    @Schema(description = "发送者头像")
    private String senderAvatar;

    @Schema(description = "消息类型")
    private Integer type;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "媒体文件URL")
    private String mediaUrl;

    @Schema(description = "是否已读")
    private Integer isRead;

    @Schema(description = "发送时间")
    private LocalDateTime createTime;
}
