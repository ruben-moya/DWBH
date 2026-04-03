package com.cisco.gctechops.wellnesshub.interceptors;

import com.cisco.gctechops.wellnesshub.documents.TrafficData;
import com.cisco.gctechops.wellnesshub.repository.TrafficDataRepository;
import com.cisco.gctechops.wellnesshub.utils.TrafficIpAnonymizer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Component
@Slf4j
public class TrafficInterceptor implements HandlerInterceptor {

    @Autowired
    private TrafficDataRepository trafficDataRepository;

    @Autowired
    private TrafficIpAnonymizer trafficIpAnonymizer;

    @Override
    public boolean preHandle(HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) {
        LocalDateTime recordedAtUtc = LocalDateTime.now(ZoneOffset.UTC);
        TrafficData trafficData = new TrafficData();
        trafficData.setIpAddress(trafficIpAnonymizer.anonymize(request.getRemoteAddr(), recordedAtUtc));
        trafficData.setXForwardedFor(trafficIpAnonymizer.anonymize(request.getHeader("X-Forwarded-For"), recordedAtUtc));
        trafficData.setUri(request.getRequestURI());
        trafficData.setTimestamp(recordedAtUtc);
        String sessionId = Optional
                .ofNullable(request.getSession(false))
                .map(HttpSession::getId)
                .orElse(null);
        log.info("Getting session id from request: {}",
                 sessionId);
        trafficData.setSessionId(sessionId);
        trafficData.setLocale(LocaleContextHolder.getLocale());
        trafficData.setQueryString(request.getQueryString());
        trafficData.setUserAgent(request.getHeader("User-Agent"));
        trafficData.setMethod(request.getMethod());
        trafficDataRepository.save(trafficData);
        return true;
    }
}

