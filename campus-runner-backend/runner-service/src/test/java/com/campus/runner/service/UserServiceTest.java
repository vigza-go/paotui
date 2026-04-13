package com.campus.runner.service;

import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setPhone("13800138000");
        testUser.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH");
        testUser.setNickname("测试用户");
        testUser.setUserNo("2024001");
        testUser.setRealName("张三");
        testUser.setUserType(1);
        testUser.setAuthStatus(2);
        testUser.setCreditScore(100);
        testUser.setCreditLevel(1);
        testUser.setStatus(1);
        testUser.setCreateTime(LocalDateTime.now());
    }

    @Test
    void testUserEntity() {
        assertNotNull(testUser);
        assertEquals("测试用户", testUser.getNickname());
        assertEquals("13800138000", testUser.getPhone());
        assertEquals(100, testUser.getCreditScore());
    }

    @Test
    void testUserStatus() {
        assertEquals(1, testUser.getStatus());
        testUser.setStatus(0);
        assertEquals(0, testUser.getStatus());
    }

    @Test
    void testUserCreditScore() {
        int initialScore = testUser.getCreditScore();
        testUser.setCreditScore(initialScore + 10);
        assertEquals(110, testUser.getCreditScore());
    }
}
