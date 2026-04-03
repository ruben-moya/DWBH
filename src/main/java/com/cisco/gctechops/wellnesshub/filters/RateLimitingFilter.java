package com.cisco.gctechops.wellnesshub.filters;

import com.cisco.gctechops.wellnesshub.services.AllowedIPService;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitingFilter implements Filter {
    private final ConcurrentHashMap<String, RateLimiter> rateLimiters = new ConcurrentHashMap<>();

    private final RateLimiterRegistry rateLimiterRegistry;
    private final AllowedIPService allowedIPService;
    private final String limiterName;

    public RateLimitingFilter(RateLimiterRegistry rateLimiterRegistry, AllowedIPService allowedIPService, String limiterName) {
        this.rateLimiterRegistry = rateLimiterRegistry;
        this.limiterName = limiterName;
        this.allowedIPService = allowedIPService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String clientIp = httpRequest.getRemoteAddr();

        if (isAllowed(clientIp)) {
            chain.doFilter(request,
                           response);
            return;
        }

        RateLimiter rateLimiter = rateLimiters.computeIfAbsent(clientIp,
                                                               ip -> rateLimiterRegistry.rateLimiter(limiterName));

        if (!rateLimiter.acquirePermission()) {
            httpRequest.setAttribute("rateLimitExceeded",
                                     true);
        }
        chain.doFilter(request,
                       response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization logic if needed
    }

    @Override
    public void destroy() {
        // Cleanup logic if needed
    }

    private boolean isAllowed(String ip) {
        return allowedIPService
                .getAllowedIPs()
                .stream()
                .anyMatch(allowedIP -> allowedIP
                        .getIp()
                        .equals(ip));
    }
}
