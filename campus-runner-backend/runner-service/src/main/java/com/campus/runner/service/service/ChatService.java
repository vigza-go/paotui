package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.ChatMessageDTO;
import com.campus.runner.service.entity.ChatMessage;
import com.campus.runner.service.entity.ChatSession;
import com.campus.runner.service.vo.ChatMessageVO;

public interface ChatService extends IService<ChatMessage> {

    ChatSession getOrCreateSession(Long orderId);

    void sendMessage(ChatMessageDTO messageDTO);

    Page<ChatMessageVO> getMessageHistory(Long sessionId, Integer pageNum, Integer pageSize);

    void markAsRead(Long sessionId, Long userId);

    Integer getUnreadCount(Long userId);
}
