package com.cisco.gctechops.wellnesshub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.mongo.JdkMongoSessionConverter;
import org.springframework.session.data.mongo.config.annotation.web.http.EnableMongoHttpSession;

import java.time.Duration;

@Configuration
@EnableMongoHttpSession(maxInactiveIntervalInSeconds = 7200)
public class MongoSessionConfig {
    @Value("${application.session.durationHours}")
    private Integer sessionDurationHours;

    @Bean
    public JdkMongoSessionConverter mongoSessionConverter() {
        return new JdkMongoSessionConverter(Duration.ofHours(sessionDurationHours));
    }
}
