package com.example.logpilot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * VERSION A (profile "basic")
 * Generated from Prompt A: "Add logs that help troubleshoot failed logins."
 * No field restrictions were given in the prompt.
 */
@RestController
@Profile("basic")
public class AuthControllerBasic {

    private static final Logger log = LoggerFactory.getLogger(AuthControllerBasic.class);
    private final AuthService authService;

    public AuthControllerBasic(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        log.info("Login attempt, email={}", request.getEmail());
        boolean ok = authService.authenticate(request.getEmail(), request.getPassword());
        long duration = System.currentTimeMillis() - start;
        if (!ok) {
            log.warn("Login failed, status=401, email={}, traceId={}, durationMs={}",
                    request.getEmail(), traceId, duration);
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        log.info("Login success, email={}, traceId={}, durationMs={}", request.getEmail(), traceId, duration);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
