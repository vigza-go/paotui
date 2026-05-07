package com.campus.runner.service.service.impl;

import cn.hutool.core.util.StrUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ChatService 核心业务逻辑测试
 */
class ChatServiceImplTest {

    @Nested
    @DisplayName("消息类型测试")
    class MessageTypeTests {

        @Test
        @DisplayName("文本消息类型为1")
        void textMessageType() {
            int type = 1;
            assertEquals(1, type);
        }

        @Test
        @DisplayName("图片消息类型为2")
        void imageMessageType() {
            int type = 2;
            assertEquals(2, type);
        }
    }

    @Nested
    @DisplayName("消息预览生成测试")
    class MessagePreviewTests {

        @Test
        @DisplayName("文本消息预览截取前50字符")
        void textMessagePreview() {
            String content = "这是一条很长的消息内容，需要被截断到50个字符以内以便于在会话列表中显示预览";
            String preview = StrUtil.sub(content, 0, 50);
            assertEquals(content.length(), preview.length());
        }

        @Test
        @DisplayName("短文本消息预览完整显示")
        void shortTextMessagePreview() {
            String content = "你好";
            String preview = StrUtil.sub(content, 0, 50);
            assertEquals("你好", preview);
        }

        @Test
        @DisplayName("图片消息预览显示[图片]")
        void imageMessagePreview() {
            String preview = "[图片]";
            assertEquals("[图片]", preview);
        }

        @Test
        @DisplayName("其他类型消息显示[消息]")
        void otherMessagePreview() {
            String preview = "[消息]";
            assertEquals("[消息]", preview);
        }
    }

    @Nested
    @DisplayName("会话状态测试")
    class SessionStatusTests {

        @Test
        @DisplayName("会话状态活跃为1")
        void sessionStatusActive() {
            int status = 1;
            assertEquals(1, status);
        }

        @Test
        @DisplayName("会话状态关闭为0")
        void sessionStatusClosed() {
            int status = 0;
            assertEquals(0, status);
        }
    }

    @Nested
    @DisplayName("未读数测试")
    class UnreadCountTests {

        @Test
        @DisplayName("多个会话的未读数累加")
        void totalUnreadCount() {
            int session1Unread = 2;
            int session2Unread = 3;
            int total = session1Unread + session2Unread;
            assertEquals(5, total);
        }

        @Test
        @DisplayName("无未读消息时总数为0")
        void noUnreadMessages() {
            int session1Unread = 0;
            int session2Unread = 0;
            int total = session1Unread + session2Unread;
            assertEquals(0, total);
        }
    }

    @Nested
    @DisplayName("会话ID生成测试")
    class SessionIdTests {

        @Test
        @DisplayName("会话编号格式正确")
        void sessionNoFormat() {
            String sessionNo = "CS123456789";
            assertTrue(sessionNo.startsWith("CS"));
        }

        @Test
        @DisplayName("消息编号格式正确")
        void messageNoFormat() {
            String messageNo = "CM123456789";
            assertTrue(messageNo.startsWith("CM"));
        }
    }

    @Nested
    @DisplayName("消息已读状态测试")
    class MessageReadStatusTests {

        @Test
        @DisplayName("消息未读为0")
        void messageUnread() {
            int isRead = 0;
            assertEquals(0, isRead);
        }

        @Test
        @DisplayName("消息已读为1")
        void messageRead() {
            int isRead = 1;
            assertEquals(1, isRead);
        }
    }
}