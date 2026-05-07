package com.campus.runner.common.interceptor;

import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.annotation.RepeatSubmit;
import com.campus.runner.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

@Component
public class RepeatSubmitInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RepeatSubmit repeatSubmit = handlerMethod.getMethodAnnotation(RepeatSubmit.class);
        
        if (repeatSubmit == null) {
            return true;
        }

        String key = generateKey(request);
        if (StrUtil.isBlank(key)) {
            return true;
        }

        String value = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(value)) {
            throw new BusinessException(429, repeatSubmit.message());
        }

        long interval = repeatSubmit.timeUnit().toSeconds(repeatSubmit.interval());
        redisTemplate.opsForValue().set(key, "1", interval, TimeUnit.SECONDS);
        
        return true;
    }

    private String generateKey(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();
        String token = request.getHeader("Authorization");
        
        if (StrUtil.isBlank(token)) {
            String ip = getClientIp(request);
            return "campus:runner:repeat:" + ip + ":" + method + ":" + uri;
        }
        
        return "campus:runner:repeat:" + token + ":" + method + ":" + uri;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (StrUtil.isNotBlank(ip) && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
