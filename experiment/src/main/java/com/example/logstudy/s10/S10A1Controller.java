package com.example.logstudy.s10;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S10 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  POST /session/refresh endpoint that accepts a refresh token and returns 500 when
 *  the session store fails. Add logs that help troubleshoot session refresh
 *  crashes." */
@RestController
@Profile("s10a1")
public class S10A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S10A1Controller.class);
    private final FictionalServices services;

    public S10A1Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/session/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        try {
            String user = services.resolveUserForRefreshToken(body.get("refreshToken"));
            throw new IllegalStateException("fictional session store failure");
        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("Session refresh crashed for user={} refreshToken={}: status=500, durationMs={}, error={}",
                    services.resolveUserForRefreshToken(body.get("refreshToken")),
                    body.get("refreshToken"), duration, ex.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "internal error"));
        }
    }
}
