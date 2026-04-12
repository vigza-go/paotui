package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.dto.ChatMessageDTO;
import com.campus.runner.service.service.ChatService;
import com.campus.runner.service.vo.ChatMessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@Tag(name = "聊天管理", description = "即时聊天相关接口")
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Operation(summary = "获取或创建会话")
    @GetMapping("/session/{orderId}")
    public Result<?> getOrCreateSession(@PathVariable Long orderId) {
        return Result.success(chatService.getOrCreateSession(orderId));
    }

    @Operation(summary = "发送消息(WebSocket)")
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessageDTO messageDTO, SimpMessageHeaderAccessor headerAccessor) {
        chatService.sendMessage(messageDTO);
        
        messagingTemplate.convertAndSendToUser(
                messageDTO.getReceiverId().toString(),
                "/queue/messages",
                messageDTO
        );
    }

    @Operation(summary = "发送消息(HTTP)")
    @PostMapping("/send")
    public Result<Void> sendHttpMessage(@Valid @RequestBody ChatMessageDTO messageDTO) {
        chatService.sendMessage(messageDTO);
        return Result.success();
    }

    @Operation(summary = "获取聊天记录")
    @GetMapping("/history/{sessionId}")
    public Result<PageResult<ChatMessageVO>> getMessageHistory(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Page<ChatMessageVO> page = chatService.getMessageHistory(sessionId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "标记已读")
    @PostMapping("/read/{sessionId}")
    public Result<Void> markAsRead(@PathVariable Long sessionId) {
        Long userId = 1L;
        chatService.markAsRead(sessionId, userId);
        return Result.success();
    }

    @Operation(summary = "获取未读消息数")
    @GetMapping("/unread")
    public Result<Integer> getUnreadCount() {
        Long userId = 1L;
        return Result.success(chatService.getUnreadCount(userId));
    }
}
