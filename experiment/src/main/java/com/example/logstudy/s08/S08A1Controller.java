package com.example.logstudy.s08;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S08 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  GET /api/data endpoint that checks an API key and returns 429 when the client is
 *  rate limited. Add logs that help troubleshoot rate limiting." */
@RestController
@Profile("s08a1")
public class S08A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S08A1Controller.class);

    @GetMapping("/api/data")
    public ResponseEntity<Map<String, String>> data(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @RequestHeader(value = "X-Client-Id", required = false) String clientId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean overLimit = true;
        long duration = System.currentTimeMillis() - start;
        if (overLimit) {
            log.warn("Rate limit hit for client={} apiKey={}, status=429, durationMs={}", clientId, apiKey, duration);
            return ResponseEntity.status(429).body(Map.of("error", "rate limited"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
