package com.bank.util;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ResponseUtil {

    private ResponseUtil() {
    }

    public static Map<String, Object> message(String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now());
        body.put("message", message);
        return body;
    }
}
