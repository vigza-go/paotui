package com.campus.runner.common.utils;

public class AdminContextHolder {

    private static final ThreadLocal<Long> ADMIN_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ADMIN_USERNAME_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ADMIN_ROLE_HOLDER = new ThreadLocal<>();

    public static void setAdminId(Long adminId) {
        ADMIN_ID_HOLDER.set(adminId);
    }

    public static Long getAdminId() {
        return ADMIN_ID_HOLDER.get();
    }

    public static void setAdminUsername(String username) {
        ADMIN_USERNAME_HOLDER.set(username);
    }

    public static String getAdminUsername() {
        return ADMIN_USERNAME_HOLDER.get();
    }

    public static void setAdminRole(String role) {
        ADMIN_ROLE_HOLDER.set(role);
    }

    public static String getAdminRole() {
        return ADMIN_ROLE_HOLDER.get();
    }

    public static void clear() {
        ADMIN_ID_HOLDER.remove();
        ADMIN_USERNAME_HOLDER.remove();
        ADMIN_ROLE_HOLDER.remove();
    }

    public static boolean isLogin() {
        return getAdminId() != null;
    }
}
