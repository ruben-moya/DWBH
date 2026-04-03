package com.cisco.gctechops.wellnesshub.filters;

import com.cisco.gctechops.wellnesshub.services.BlockedIPService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class IPBlockFilter implements Filter {
    private final BlockedIPService blockedIPService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String clientIP = httpRequest.getRemoteAddr();

        if (isBlocked(clientIP)) {
            response
                    .getWriter()
                    .write("Your IP address is blocked.");
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            return;
        }

        chain.doFilter(request,
                       response);
    }

    private boolean isBlocked(String ip) {
        return blockedIPService
                .getBlockedIPs()
                .stream()
                .anyMatch(blockedIP -> blockedIP
                        .getIp()
                        .equals(ip));
    }

    @Override
    public void destroy() {
        // Cleanup logic if needed
    }
}