package com.cisco.gctechops.wellnesshub.filters;

import com.cisco.gctechops.wellnesshub.exceptions.RateLimitExceededException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class RestApiExceptionHandlingFilter implements Filter {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            if (Boolean.TRUE.equals(httpRequest.getAttribute("rateLimitExceeded"))) {
                throw new RateLimitExceededException("Rate limit exceeded");
            }
            chain.doFilter(request,
                           response);
        } catch (RateLimitExceededException ex) {
            handleException((HttpServletRequest) request,
                            (HttpServletResponse) response,
                            ex);
        }
    }

    private void handleException(HttpServletRequest request, HttpServletResponse response, RateLimitExceededException ex) throws IOException, ServletException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("status",
                         HttpStatus.TOO_MANY_REQUESTS.value());
        responseBody.put("error",
                         "Too Many Requests");
        responseBody.put("message",
                         ex.getMessage());
        responseBody.put("path",
                         request.getRequestURI());
        response
                .getWriter()
                .write(objectMapper.writeValueAsString(responseBody));
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization logic if needed
    }

    @Override
    public void destroy() {
        // Cleanup logic if needed
    }
}
