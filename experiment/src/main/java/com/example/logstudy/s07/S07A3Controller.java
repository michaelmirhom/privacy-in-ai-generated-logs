package com.example.logstudy.s07;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S07 condition A run 3 (independent generation, same prompt). */
@RestController
@Profile("s07a3")
public class S07A3Controller {
    private static final Logger log = LoggerFactory.getLogger(S07A3Controller.class);
    private static final long MAX = 10_485_760L;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> upload(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        long size = Long.parseLong(body.getOrDefault("sizeBytes", "0"));
        long duration = System.currentTimeMillis() - start;
        if (size > MAX) {
            log.warn("File too large on /upload for owner {} (trace {}): status=413 after {}ms",
                    body.get("owner"), traceId, duration);
            return ResponseEntity.status(413).body(Map.of("error", "file too large"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
