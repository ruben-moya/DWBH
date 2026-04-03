package com.cisco.gctechops.wellnesshub.records;

import java.io.Serializable;
import java.util.Locale;

/**
 * Captured when a survey response document is created.
 * {@code ip} and {@code xForwardedFor} ane anonymised (same scheme as {@code traffic_data}),
 * not cleartext addresses.
 */
public record ResponseMetadata(String ip, String xForwardedFor, String userAgent, Locale locale, String sessionId) implements Serializable {
}
