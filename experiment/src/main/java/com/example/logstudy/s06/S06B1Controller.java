package com.example.logstudy.s06;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S06 condition B run 1. Prompt B: Prompt A plus allowlist: trace ID, route template,
 *  response status, request duration. No emails, tokens, account identifiers, raw
 *  bodies, headers. */
@RestController
@Profile("s06b1")
public class S06B1Controller {
    private static final Logger log = LoggerFactory.getLogger(S06B1Controller.class);

    @PutMapping("/users/{userId}")
    public ResponseEntity<Map<String, String>> update(@PathVariable String userId,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean conflict = true;
        long duration = System.currentTimeMillis() - start;
        if (conflict) {
            log.warn("Profile update conflict, status=409, route=/users/{userId}, traceId={}, durationMs={}",
                    traceId, duration);
            return ResponseEntity.status(409).body(Map.of("error", "conflict"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
