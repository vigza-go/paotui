package com.campus.runner.common.config;

import com.campus.runner.common.interceptor.AuthenticationInterceptor;
import com.campus.runner.common.interceptor.RepeatSubmitInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthenticationInterceptor authenticationInterceptor;

    @Autowired
    private RepeatSubmitInterceptor repeatSubmitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(repeatSubmitInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/error", "/doc.html", "/swagger-resources/**", "/webjars/**", "/v3/**");

        registry.addInterceptor(authenticationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/error",
                        "/doc.html",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/v3/**",
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/sms/**",
                        "/api/task/list",
                        "/api/task/{id}",
                        "/ws/**",
                        "/chat/**"
                );
    }
}
