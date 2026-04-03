package com.cisco.gctechops.wellnesshub.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;


@Component
public class TrafficIpAnonymizer {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String DAILY_KEY_INFO_PREFIX = "traffic-daily-v1|";
    private static final DateTimeFormatter ISO_DAY = DateTimeFormatter.ISO_LOCAL_DATE;

    private final byte[] secretBytes;

    public TrafficIpAnonymizer(@Value("${traffic.anonymization.salt:change-this-secret-salt-in-production}") String salt) {
        if (salt == null || salt.isEmpty()) {
            throw new IllegalArgumentException("traffic.anonymization.salt must be set");
        }
        this.secretBytes = salt.getBytes(StandardCharsets.UTF_8);
    }

    public String anonymize(String value, LocalDateTime eventTime) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        if (eventTime == null) {
            throw new IllegalArgumentException("eventTime is required for traffic anonymization");
        }
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        String utcDay = eventTime.toLocalDate().format(ISO_DAY);
        try {
            byte[] dailyKey = hmac(secretBytes, DAILY_KEY_INFO_PREFIX + utcDay);
            byte[] token = hmac(dailyKey, normalized);
            return HexFormat.of().formatHex(token);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA256 not available or misconfigured", e);
        }
    }

    private static byte[] hmac(byte[] key, String message) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(HMAC_SHA256);
        mac.init(new SecretKeySpec(key, HMAC_SHA256));
        return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
    }
}
