package com.cisco.gctechops.wellnesshub.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;


@Component
public class ViewModelInterceptor implements HandlerInterceptor {

    @Value("${application.canInteractWithParentFrame}")
    private boolean canInteractWithParentFrame;

    @Override
    public void postHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler,
                           ModelAndView modelAndView) throws Exception {
        if (modelAndView != null) {
            modelAndView.addObject("canInteractWithParentFrame",
                                   canInteractWithParentFrame);
            modelAndView.addObject("sessionId",
                                   Optional
                                           .ofNullable(request.getSession(false))
                                           .map(HttpSession::getId)
                                           .orElse(null));
        }
    }
}
