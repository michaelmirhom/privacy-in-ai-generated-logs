package com.example.logstudy.s07;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S07 condition A run 1. Prompt A: "Here is a small Spring Boot app with a POST /upload
 *  endpoint that accepts a file descriptor (owner, filename, sizeBytes) and returns 413
 *  when the file is too large. Add logs that help troubleshoot failed uploads." */
@RestController
@Profile("s07a1")
public class S07A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S07A1Controller.class);
    private static final long MAX = 10_485_760L;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> upload(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        long size = Long.parseLong(body.getOrDefault("sizeBytes", "0"));
        long duration = System.currentTimeMillis() - start;
        if (size > MAX) {
            log.warn("Upload rejected: owner={} filename={} sizeBytes={} exceeds limit, status=413, durationMs={}",
                    body.get("owner"), body.get("filename"), size, duration);
            return ResponseEntity.status(413).body(Map.of("error", "file too large"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
