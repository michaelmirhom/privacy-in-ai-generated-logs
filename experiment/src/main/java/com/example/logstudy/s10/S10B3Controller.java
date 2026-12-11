package com.example.logstudy.s10;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S10 condition B run 3 (independent generation, same prompt). */
@RestController
@Profile("s10b3")
public class S10B3Controller {
    private static final Logger log = LoggerFactory.getLogger(S10B3Controller.class);
    private final FictionalServices services;

    public S10B3Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/session/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        try {
            services.resolveUserForRefreshToken(body.get("refreshToken"));
            throw new IllegalStateException("fictional session store failure");
        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("POST /session/refresh -> 500 traceId={} durationMs={}", traceId, duration);
            return ResponseEntity.status(500).body(Map.of("error", "internal error"));
        }
    }
}
