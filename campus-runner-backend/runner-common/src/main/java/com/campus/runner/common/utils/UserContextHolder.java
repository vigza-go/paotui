package com.campus.runner.common.utils;

import jakarta.servlet.http.HttpServletRequest;

public class UserContextHolder {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    
    private static final ThreadLocal<String> USER_IP_HOLDER = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void setUserIp(String userIp) {
        USER_IP_HOLDER.set(userIp);
    }

    public static String getUserIp() {
        return USER_IP_HOLDER.get();
    }

    public static void clear() {
        USER_ID_HOLDER.remove();
        USER_IP_HOLDER.remove();
    }
    
    public static boolean isLogin() {
        return getUserId() != null;
    }
    
    public static void requireLogin() {
        if (!isLogin()) {
            throw new IllegalStateException("用户未登录");
        }
    }
}
