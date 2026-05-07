package com.campus.runner.common.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Aspect
@Component
public class LogAspect {
    
    private static final String TRACE_ID_KEY = "traceId";

    @Pointcut("execution(* com.campus.runner..controller.*.*(..))")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return point.proceed();
        }
        
        HttpServletRequest request = attributes.getRequest();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String ip = getClientIp(request);
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = point.getSignature().getName();
        Object[] args = point.getArgs();
        String traceId = MDC.get(TRACE_ID_KEY);
        
        String params = getParams(args);
        
        log.info("[{}] 请求开始 => IP: {}, 方法: {} {}, 类: {}, 方法: {}, 参数: {}",
                traceId, ip, method, uri, className, methodName, params);
        
        Object result = null;
        try {
            result = point.proceed();
            return result;
        } finally {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            String resultStr = result != null ? JSONUtil.toJsonStr(result) : "null";
            if (resultStr.length() > 500) {
                resultStr = resultStr.substring(0, 500) + "...";
            }
            
            log.info("[{}] 请求结束 => 耗时: {}ms, 结果: {}", traceId, duration, resultStr);
        }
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

    private String getParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "无";
        }
        
        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (arg == null) {
                sb.append("null, ");
            } else if (arg instanceof HttpServletRequest) {
                sb.append("HttpServletRequest, ");
            } else if (arg instanceof HttpServletResponse) {
                sb.append("HttpServletResponse, ");
            } else {
                try {
                    String json = JSONUtil.toJsonStr(arg);
                    if (json.length() > 200) {
                        json = json.substring(0, 200) + "...";
                    }
                    sb.append(json).append(", ");
                } catch (Exception e) {
                    sb.append(arg.getClass().getSimpleName()).append(", ");
                }
            }
        }
        
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 2);
        }
        return sb.toString();
    }
}
