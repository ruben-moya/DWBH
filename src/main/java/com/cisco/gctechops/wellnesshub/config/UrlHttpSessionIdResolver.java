package com.cisco.gctechops.wellnesshub.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.session.web.http.HttpSessionIdResolver;

import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class UrlHttpSessionIdResolver implements HttpSessionIdResolver {
    private final String sessionIdParameterName;

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        String sessionId = request.getParameter(sessionIdParameterName);

        return (sessionId != null) ? Collections.singletonList(sessionId) : Collections.emptyList();
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
        // This method can be left empty since we're relying on the URL parameter for session ID
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        // This method can be left empty as well
    }
}
