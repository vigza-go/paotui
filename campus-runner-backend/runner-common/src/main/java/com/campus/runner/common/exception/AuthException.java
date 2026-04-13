package com.campus.runner.common.exception;

public class AuthException extends BusinessException {
    public AuthException(String message) {
        super(401, message);
    }
    
    public static AuthException unauthorized() {
        return new AuthException("未登录或token已过期");
    }
    
    public static AuthException tokenExpired() {
        return new AuthException("登录已过期，请重新登录");
    }
    
    public static AuthException tokenInvalid() {
        return new AuthException("无效的登录凭证");
    }
    
    public static AuthException notVerified() {
        return new AuthException("账号未完成身份认证");
    }
}
