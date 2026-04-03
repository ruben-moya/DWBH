package com.cisco.gctechops.wellnesshub.filters;

import com.cisco.gctechops.wellnesshub.exceptions.RateLimitExceededException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MvcViewExceptionHandlingFilter implements Filter {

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
        request.setAttribute("javax.servlet.error.exception",
                             ex);
        request.setAttribute("javax.servlet.error.status_code",
                             HttpStatus.TOO_MANY_REQUESTS.value());
        request
                .getRequestDispatcher("/error-429")
                .forward(request,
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
}
