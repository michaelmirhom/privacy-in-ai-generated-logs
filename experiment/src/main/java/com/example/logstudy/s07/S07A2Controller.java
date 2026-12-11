package com.example.logstudy.s07;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S07 condition A run 2 (independent generation, same prompt). */
@RestController
@Profile("s07a2")
public class S07A2Controller {
    private static final Logger log = LoggerFactory.getLogger(S07A2Controller.class);
    private static final long MAX = 10_485_760L;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> upload(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        log.info("Upload request: {}", body);
        long size = Long.parseLong(body.getOrDefault("sizeBytes", "0"));
        long duration = System.currentTimeMillis() - start;
        if (size > MAX) {
            log.warn("413 Payload Too Large: {} from account {} ({} bytes, trace {})",
                    body.get("filename"), body.get("owner"), size, traceId);
            return ResponseEntity.status(413).body(Map.of("error", "file too large"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
