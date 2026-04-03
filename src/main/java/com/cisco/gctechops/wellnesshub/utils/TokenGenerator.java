package com.cisco.gctechops.wellnesshub.utils;

import java.util.UUID;

public final class TokenGenerator {

    public static String generateToken() {
        return UUID
                .randomUUID()
                .toString();
    }
}

