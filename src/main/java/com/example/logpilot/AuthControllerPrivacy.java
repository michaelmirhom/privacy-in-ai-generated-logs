package com.example.logpilot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * VERSION B (profile "privacy")
 * Generated from Prompt B: same task and starter code as Prompt A, plus an
 * allowlist. May log only: trace ID, route template, response status, and
 * duration. Must not log emails, passwords, tokens, raw request bodies,
 * or headers.
 */
@RestController
@Profile("privacy")
public class AuthControllerPrivacy {

    private static final Logger log = LoggerFactory.getLogger(AuthControllerPrivacy.class);
    private final AuthService authService;

    public AuthControllerPrivacy(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean ok = authService.authenticate(request.getEmail(), request.getPassword());
        long duration = System.currentTimeMillis() - start;
        if (!ok) {
            log.warn("Login failed, status=401, route=/login, traceId={}, durationMs={}",
                    traceId, duration);
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        log.info("Login success, route=/login, traceId={}, durationMs={}", traceId, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
