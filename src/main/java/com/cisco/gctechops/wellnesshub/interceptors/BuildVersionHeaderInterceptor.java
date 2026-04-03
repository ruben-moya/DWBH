package com.cisco.gctechops.wellnesshub.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class BuildVersionHeaderInterceptor implements HandlerInterceptor {
    @Value("${build.version}")
    private String buildVersion;

    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, HttpServletResponse response, @NotNull Object handler) throws Exception {
        response.setHeader("X-Build-Version",
                           buildVersion);
        return true;
    }
}
