package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "聊天消息")
public class ChatMessageDTO {

    @Schema(description = "会话ID")
    @NotNull(message = "会话ID不能为空")
    private Long sessionId;

    @Schema(description = "订单ID")
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "消息类型: 1-文本 2-图片")
    @NotNull(message = "消息类型不能为空")
    private Integer type;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "媒体文件URL")
    private String mediaUrl;
}
