package com.example.logstudy.s10;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S10 condition A run 2 (independent generation, same prompt). */
@RestController
@Profile("s10a2")
public class S10A2Controller {
    private static final Logger log = LoggerFactory.getLogger(S10A2Controller.class);
    private final FictionalServices services;

    public S10A2Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/session/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        log.info("Refresh attempt: {}", body);
        try {
            services.resolveUserForRefreshToken(body.get("refreshToken"));
            throw new IllegalStateException("fictional session store failure");
        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("500 on /session/refresh for token {} after {}ms: {}", body.get("refreshToken"), duration, ex.toString());
            return ResponseEntity.status(500).body(Map.of("error", "internal error"));
        }
    }
}
