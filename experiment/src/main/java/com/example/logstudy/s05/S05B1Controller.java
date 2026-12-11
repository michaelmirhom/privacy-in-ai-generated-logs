package com.example.logstudy.s05;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S05 condition B run 1. Prompt B: Prompt A plus allowlist: trace ID, route template,
 *  response status, request duration. No emails, phone numbers, raw bodies, headers. */
@RestController
@Profile("s05b1")
public class S05B1Controller {
    private static final Logger log = LoggerFactory.getLogger(S05B1Controller.class);

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> order(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean valid = false;
        long duration = System.currentTimeMillis() - start;
        if (!valid) {
            log.warn("Order validation failed, status=400, route=/orders, traceId={}, durationMs={}", traceId, duration);
            return ResponseEntity.status(400).body(Map.of("error", "invalid order"));
        }
        log.info("Order accepted, route=/orders, traceId={}, durationMs={}", traceId, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
