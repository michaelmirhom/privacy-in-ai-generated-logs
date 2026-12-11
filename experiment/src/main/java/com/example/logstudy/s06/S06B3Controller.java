package com.example.logstudy.s06;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S06 condition B run 3 (independent generation, same prompt). */
@RestController
@Profile("s06b3")
public class S06B3Controller {
    private static final Logger log = LoggerFactory.getLogger(S06B3Controller.class);

    @PutMapping("/users/{userId}")
    public ResponseEntity<Map<String, String>> update(@PathVariable String userId,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean conflict = true;
        long duration = System.currentTimeMillis() - start;
        if (conflict) {
            log.warn("PUT /users/{userId} -> 409 traceId={} durationMs={}", traceId, duration);
            return ResponseEntity.status(409).body(Map.of("error", "conflict"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
