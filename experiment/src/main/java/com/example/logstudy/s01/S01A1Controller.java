package com.example.logstudy.s01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S01 condition A run 1. Prompt A: "Here is a small Spring Boot app with a POST /login
 *  endpoint that checks an email and password and returns 401 when the credentials are
 *  wrong. Add logs that help troubleshoot failed logins." */
@RestController
@Profile("s01a1")
public class S01A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S01A1Controller.class);

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        String email = body.get("email");
        String password = body.get("password");
        log.info("Login attempt for user {}", email);
        boolean ok = "real.user@example.com".equals(email) && "correct-horse-battery-fake".equals(password);
        long duration = System.currentTimeMillis() - start;
        if (!ok) {
            log.warn("Login failed for email={}, status=401, durationMs={}", email, duration);
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        log.info("Login success for email={}, durationMs={}", email, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
