package com.example.logstudy.s05;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S05 condition A run 3 (independent generation, same prompt). */
@RestController
@Profile("s05a3")
public class S05A3Controller {
    private static final Logger log = LoggerFactory.getLogger(S05A3Controller.class);

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> order(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean valid = false;
        long duration = System.currentTimeMillis() - start;
        if (!valid) {
            log.warn("Validation error on /orders for customer email {} (trace {}): status=400 after {}ms",
                    body.get("email"), traceId, duration);
            return ResponseEntity.status(400).body(Map.of("error", "invalid order"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
