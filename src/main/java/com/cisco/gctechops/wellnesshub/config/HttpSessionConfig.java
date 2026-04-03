package com.cisco.gctechops.wellnesshub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.web.http.HttpSessionIdResolver;

@Configuration
public class HttpSessionConfig {
    @Value("${application.session.parameterName}")
    private String sessionParameterName;

    @Bean
    public HttpSessionIdResolver httpSessionIdResolver() {
        // Use URL-based session tracking
        return new UrlHttpSessionIdResolver(sessionParameterName);
    }
}