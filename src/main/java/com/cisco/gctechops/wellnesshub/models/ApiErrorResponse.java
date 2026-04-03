package com.cisco.gctechops.wellnesshub.models;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Getter
public class ApiErrorResponse {

    String message;
    List<String> errors;
    LocalDateTime timestamp;

    public ApiErrorResponse(List<String> errors) {
        this.timestamp = LocalDateTime.now(ZoneOffset.UTC);
        this.errors = errors;
        this.message = StringUtils.join(errors,
                                        ',');

    }

    public ApiErrorResponse(String message) {
        this.timestamp = LocalDateTime.now(ZoneOffset.UTC);
        this.message = message;
    }

    public ApiErrorResponse(RuntimeException e) {
        this.timestamp = LocalDateTime.now(ZoneOffset.UTC);
        this.message = e.getMessage();
    }
    public ApiErrorResponse(Exception e) {
        this.timestamp = LocalDateTime.now(ZoneOffset.UTC);
        this.message = e.getMessage();
    }
}
