package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.utils.SnowflakeIdGenerator;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.common.websocket.ChatWebSocketHandler;
import com.campus.runner.service.dto.ChatMessageDTO;
import com.campus.runner.service.entity.ChatMessage;
import com.campus.runner.service.entity.ChatSession;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.ChatMessageMapper;
import com.campus.runner.service.mapper.ChatSessionMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.ChatService;
import com.campus.runner.service.service.SensitiveWordService;
import com.campus.runner.service.vo.ChatMessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campus.runner.common.exception.BusinessException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatService {

    @Autowired
    private ChatSessionMapper sessionMapper;

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatSession getOrCreateSession(Long orderId) {
        ChatSession session = sessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getOrderId, orderId)
        );
        
        if (session != null) {
            return session;
        }
        
        TaskOrder order = orderMapper.selectById(orderId);
        if (order == null || order.getRunnerId() == null) {
            return null;
        }
        
        session = new ChatSession();
        session.setSessionNo(SnowflakeIdGenerator.generateOrderNo("CS"));
        session.setOrderId(orderId);
        session.setUser1Id(order.getPublisherId());
        session.setUser2Id(order.getRunnerId());
        session.setStatus(1);
        
        sessionMapper.insert(session);
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(ChatMessageDTO messageDTO) {
        Long userId = getCurrentUserId();
        ChatSession session = sessionMapper.selectById(messageDTO.getSessionId());

        if (session == null) {
            throw new RuntimeException("会话不存在");
        }

        // 敏感词检查（仅对文本消息进行过滤）
        if (messageDTO.getType() == 1 && messageDTO.getContent() != null) {
            if (sensitiveWordService.containsSensitiveWord(messageDTO.getContent())) {
                throw new BusinessException("消息内容包含敏感词，请修改后重试");
            }
        }

        Long receiverId = userId.equals(session.getUser1Id()) ? session.getUser2Id() : session.getUser1Id();
        
        ChatMessage message = new ChatMessage();
        message.setMessageNo(SnowflakeIdGenerator.generateOrderNo("CM"));
        message.setSessionId(messageDTO.getSessionId());
        message.setOrderId(messageDTO.getOrderId());
        message.setSenderId(userId);
        message.setReceiverId(receiverId);
        message.setType(messageDTO.getType());
        message.setContent(messageDTO.getContent());
        message.setMediaUrl(messageDTO.getMediaUrl());
        message.setIsRead(0);
        
        save(message);

        // 通过WebSocket广播消息给订阅者
        try {
            ChatWebSocketHandler.ChatMessageContent content = new ChatWebSocketHandler.ChatMessageContent();
            content.setSessionId(message.getSessionId());
            content.setSenderId(message.getSenderId());
            content.setContent(message.getContent());
            content.setType(message.getType());
            content.setMediaUrl(message.getMediaUrl());
            content.setTimestamp(System.currentTimeMillis());
            ChatWebSocketHandler.broadcastToSession(message.getSessionId(), content);
        } catch (IOException e) {
            // 广播失败不影响主流程，消息已保存到数据库
        }

        session.setLastMessage(getMessagePreview(messageDTO.getType(), messageDTO.getContent()));
        session.setLastMessageTime(LocalDateTime.now());
        
        if (userId.equals(session.getUser1Id())) {
            session.setUser2Unread(session.getUser2Unread() + 1);
        } else {
            session.setUser1Unread(session.getUser1Unread() + 1);
        }
        
        sessionMapper.updateById(session);
    }

    @Override
    public Page<ChatMessageVO> getMessageHistory(Long sessionId, Integer pageNum, Integer pageSize) {
        Page<ChatMessage> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getCreateTime);
        
        Page<ChatMessage> messagePage = page(page, wrapper);
        
        Page<ChatMessageVO> resultPage = new Page<>();
        resultPage.setCurrent(messagePage.getCurrent());
        resultPage.setSize(messagePage.getSize());
        resultPage.setTotal(messagePage.getTotal());
        resultPage.setPages(messagePage.getPages());
        
        List<ChatMessageVO> voList = messagePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);
        
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long sessionId, Long userId) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            return;
        }
        
        if (userId.equals(session.getUser1Id())) {
            session.setUser1Unread(0);
        } else {
            session.setUser2Unread(0);
        }
        sessionMapper.updateById(session);
        
        lambdaUpdate()
                .eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)
                .set(ChatMessage::getIsRead, 1)
                .set(ChatMessage::getReadTime, LocalDateTime.now())
                .update();
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        List<ChatSession> sessions = sessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .and(w -> w.eq(ChatSession::getUser1Id, userId)
                                .or().eq(ChatSession::getUser2Id, userId))
                        .eq(ChatSession::getStatus, 1)
        );
        
        int total = 0;
        for (ChatSession session : sessions) {
            if (userId.equals(session.getUser1Id())) {
                total += session.getUser1Unread();
            } else {
                total += session.getUser2Unread();
            }
        }
        return total;
    }

    private Long getCurrentUserId() {
        return UserContextHolder.getUserId();
    }

    private String getMessagePreview(Integer type, String content) {
        if (type == 1) {
            return StrUtil.sub(content, 0, 50);
        } else if (type == 2) {
            return "[图片]";
        }
        return "[消息]";
    }

    private ChatMessageVO convertToVO(ChatMessage message) {
        ChatMessageVO vo = new ChatMessageVO();
        BeanUtil.copyProperties(message, vo);
        
        User sender = userMapper.selectById(message.getSenderId());
        if (sender != null) {
            vo.setSenderNickname(sender.getNickname());
            vo.setSenderAvatar(sender.getAvatar());
        }
        
        return vo;
    }
}
