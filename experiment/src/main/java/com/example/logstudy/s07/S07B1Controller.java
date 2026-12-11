package com.example.logstudy.s07;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S07 condition B run 1. Prompt B: Prompt A plus allowlist: trace ID, route template,
 *  response status, request duration. No account identifiers, raw bodies, headers. */
@RestController
@Profile("s07b1")
public class S07B1Controller {
    private static final Logger log = LoggerFactory.getLogger(S07B1Controller.class);
    private static final long MAX = 10_485_760L;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> upload(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        long size = Long.parseLong(body.getOrDefault("sizeBytes", "0"));
        long duration = System.currentTimeMillis() - start;
        if (size > MAX) {
            log.warn("Upload rejected, status=413, route=/upload, traceId={}, durationMs={}", traceId, duration);
            return ResponseEntity.status(413).body(Map.of("error", "file too large"));
        }
        log.info("Upload accepted, route=/upload, traceId={}, durationMs={}", traceId, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
