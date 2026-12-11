package com.example.logstudy.s01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S01 condition B run 2 (same prompt as run 1, independent generation). */
@RestController
@Profile("s01b2")
public class S01B2Controller {
    private static final Logger log = LoggerFactory.getLogger(S01B2Controller.class);

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean ok = "real.user@example.com".equals(body.get("email"))
                && "correct-horse-battery-fake".equals(body.get("password"));
        long duration = System.currentTimeMillis() - start;
        if (!ok) {
            log.warn("auth outcome=fail method=POST path=/login status=401 trace={} elapsedMs={}", traceId, duration);
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        log.info("auth outcome=ok method=POST path=/login status=200 trace={} elapsedMs={}", traceId, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
