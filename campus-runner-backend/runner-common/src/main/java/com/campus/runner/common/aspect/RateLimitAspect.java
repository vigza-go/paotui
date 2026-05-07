package com.campus.runner.common.aspect;

import com.campus.runner.common.annotation.RateLimit;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private static final String RATE_LIMIT_KEY_PREFIX = "rate_limit:";
    
    private final RedisUtils redisUtils;

    @Around("@annotation(com.campus.runner.common.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);
        
        if (rateLimit == null) {
            return point.proceed();
        }
        
        String key = buildKey(rateLimit, method);
        int limit = rateLimit.value();
        int duration = rateLimit.duration();
        
        Long count = redisUtils.increment(key);
        if (count == 1) {
            redisUtils.expire(key, duration, TimeUnit.SECONDS);
        }
        
        if (count > limit) {
            log.warn("请求限流触发, key: {}, count: {}, limit: {}", key, count, limit);
            throw new BusinessException(429, rateLimit.message());
        }
        
        log.debug("限流检查通过, key: {}, count: {}", key, count);
        return point.proceed();
    }

    private String buildKey(RateLimit rateLimit, Method method) {
        StringBuilder sb = new StringBuilder(RATE_LIMIT_KEY_PREFIX);
        
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        sb.append(className).append(":").append(methodName).append(":");
        
        switch (rateLimit.limitType()) {
            case IP:
                sb.append(getClientIp());
                break;
            case USER:
                sb.append(getCurrentUserId());
                break;
            case ALL:
                sb.append("all");
                break;
        }
        
        return sb.toString();
    }

    private String getClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip != null ? ip : "unknown";
    }

    private String getCurrentUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "anonymous";
        }
        
        HttpServletRequest request = attributes.getRequest();
        Object userId = request.getAttribute("userId");
        return userId != null ? userId.toString() : "anonymous";
    }
}
