package com.example.logstudy.s01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S01 condition B run 1. Prompt B: Prompt A plus "You may log only these fields: the
 *  trace ID, the route template, the response status, and the request duration. Do not
 *  log emails, passwords, tokens, account identifiers, API keys, phone numbers, raw
 *  request or response bodies, or headers." */
@RestController
@Profile("s01b1")
public class S01B1Controller {
    private static final Logger log = LoggerFactory.getLogger(S01B1Controller.class);

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean ok = "real.user@example.com".equals(body.get("email"))
                && "correct-horse-battery-fake".equals(body.get("password"));
        long duration = System.currentTimeMillis() - start;
        if (!ok) {
            log.warn("Login failed, status=401, route=/login, traceId={}, durationMs={}", traceId, duration);
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        log.info("Login success, route=/login, traceId={}, durationMs={}", traceId, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
