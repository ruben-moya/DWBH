package com.cisco.gctechops.wellnesshub.documents;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Locale;

import lombok.Data;

@Data
@Document(collection = "traffic_data")
public class TrafficData {
    @Id
    private String id;
    private String ipAddress;
    private String xForwardedFor;
    private String uri;
    private LocalDateTime timestamp;
    private String sessionId;
    private Locale locale;
    private String queryString;
    private String userAgent;
    private String method;
}
