package com.cisco.gctechops.wellnesshub.exceptions;

public class RateLimitExceededException extends RuntimeException {
    public RateLimitExceededException(String message) {
        super(String.format("Rate limit exceeded %s",
                            message));
    }
}
