package com.campus.runner.common.interceptor;

import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.AdminContextHolder;
import com.campus.runner.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthenticationInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Admin-Token");

        if (StrUtil.isBlank(token)) {
            throw new BusinessException(401, "未登录，请先登录");
        }

        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }

        Long adminId = jwtUtils.getUserId(token);
        String username = jwtUtils.getUsername(token);

        if (adminId == null) {
            throw new BusinessException(401, "无效的登录状态");
        }

        AdminContextHolder.setAdminId(adminId);
        AdminContextHolder.setAdminUsername(username);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        AdminContextHolder.clear();
    }
}
