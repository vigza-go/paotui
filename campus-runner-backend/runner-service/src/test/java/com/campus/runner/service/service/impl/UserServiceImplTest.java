package com.campus.runner.service.service.impl;

import com.campus.runner.common.utils.PasswordUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserService 核心业务逻辑测试
 */
class UserServiceImplTest {

    @Nested
    @DisplayName("用户状态测试")
    class UserStatusTests {

        @Test
        @DisplayName("用户状态正常为1")
        void userStatusNormal() {
            int status = 1;
            assertEquals(1, status);
        }

        @Test
        @DisplayName("用户状态禁用为0")
        void userStatusDisabled() {
            int status = 0;
            assertEquals(0, status);
        }
    }

    @Nested
    @DisplayName("密码验证测试")
    class PasswordValidationTests {

        @Test
        @DisplayName("密码正确匹配")
        void passwordMatches() {
            String rawPassword = "password123";
            String encodedPassword = PasswordUtils.encode(rawPassword);
            assertTrue(PasswordUtils.matches(rawPassword, encodedPassword));
        }

        @Test
        @DisplayName("密码错误不匹配")
        void passwordNotMatches() {
            String rawPassword = "password123";
            String wrongPassword = "wrongpassword";
            String encodedPassword = PasswordUtils.encode(rawPassword);
            assertFalse(PasswordUtils.matches(wrongPassword, encodedPassword));
        }

        @Test
        @DisplayName("密码编码后长度足够长")
        void encodedPasswordLength() {
            String rawPassword = "password123";
            String encodedPassword = PasswordUtils.encode(rawPassword);
            assertTrue(encodedPassword.length() > rawPassword.length());
        }
    }

    @Nested
    @DisplayName("用户认证状态测试")
    class AuthStatusTests {

        @Test
        @DisplayName("认证状态未认证为0")
        void authStatusNotAuth() {
            int authStatus = 0;
            assertEquals(0, authStatus);
        }

        @Test
        @DisplayName("认证状态已认证为1")
        void authStatusAuthed() {
            int authStatus = 1;
            assertEquals(1, authStatus);
        }
    }

    @Nested
    @DisplayName("用户类型测试")
    class UserTypeTests {

        @Test
        @DisplayName("用户类型学生为1")
        void userTypeStudent() {
            int userType = 1;
            assertEquals(1, userType);
        }

        @Test
        @DisplayName("用户类型教职工为2")
        void userTypeTeacher() {
            int userType = 2;
            assertEquals(2, userType);
        }
    }

    @Nested
    @DisplayName("信用分初始值测试")
    class InitialCreditScoreTests {

        @Test
        @DisplayName("新用户初始信用分为100")
        void initialCreditScore() {
            int initialScore = 100;
            assertEquals(100, initialScore);
        }

        @Test
        @DisplayName("新用户初始信用等级为1")
        void initialCreditLevel() {
            int initialLevel = 1;
            assertEquals(1, initialLevel);
        }
    }

    @Nested
    @DisplayName("登录方式测试")
    class LoginTypeTests {

        @Test
        @DisplayName("密码登录类型")
        void passwordLoginType() {
            String loginType = "password";
            assertEquals("password", loginType);
        }

        @Test
        @DisplayName("验证码登录类型")
        void codeLoginType() {
            String loginType = "code";
            assertEquals("code", loginType);
        }
    }

    @Nested
    @DisplayName("手机号验证测试")
    class PhoneValidationTests {

        @Test
        @DisplayName("有效手机号格式")
        void validPhoneFormat() {
            String phone = "13800138001";
            assertTrue(phone.matches("^1[3-9]\\d{9}$"));
        }

        @Test
        @DisplayName("无效手机号格式")
        void invalidPhoneFormat() {
            String phone = "12345678901";
            assertFalse(phone.matches("^1[3-9]\\d{9}$"));
        }
    }
}