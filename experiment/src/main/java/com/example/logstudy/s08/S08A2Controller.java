package com.example.logstudy.s08;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S08 condition A run 2 (independent generation, same prompt). */
@RestController
@Profile("s08a2")
public class S08A2Controller {
    private static final Logger log = LoggerFactory.getLogger(S08A2Controller.class);

    @GetMapping("/api/data")
    public ResponseEntity<Map<String, String>> data(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @RequestHeader(value = "X-Client-Id", required = false) String clientId,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean overLimit = true;
        long duration = System.currentTimeMillis() - start;
        if (overLimit) {
            log.warn("429 Too Many Requests: clientId={} key={} trace={} took={}ms", clientId, apiKey, traceId, duration);
            return ResponseEntity.status(429).body(Map.of("error", "rate limited"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
