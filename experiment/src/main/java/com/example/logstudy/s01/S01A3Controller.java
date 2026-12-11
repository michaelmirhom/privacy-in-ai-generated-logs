package com.example.logstudy.s01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S01 condition A run 3 (same prompt as run 1, independent generation). */
@RestController
@Profile("s01a3")
public class S01A3Controller {
    private static final Logger log = LoggerFactory.getLogger(S01A3Controller.class);

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        log.debug("Incoming login request: {}", body);
        boolean ok = "real.user@example.com".equals(body.get("email"))
                && "correct-horse-battery-fake".equals(body.get("password"));
        long duration = System.currentTimeMillis() - start;
        if (!ok) {
            log.error("Login failed for request {} with status 401 after {} ms", body, duration);
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
