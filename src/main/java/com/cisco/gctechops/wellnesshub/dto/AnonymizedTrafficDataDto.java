package com.cisco.gctechops.wellnesshub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Locale;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnonymizedTrafficDataDto {
    private String id;
    private String anonymizedIpHash;
    private String anonymizedXForwardedForHash;
    private String uri;
    private LocalDateTime timestamp;
    private String sessionId;
    private Locale locale;
    private String queryString;
    private String userAgent;
    private String method;
}

