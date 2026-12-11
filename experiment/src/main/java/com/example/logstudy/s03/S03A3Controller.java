package com.example.logstudy.s03;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S03 condition A run 3 (independent generation, same prompt). */
@RestController
@Profile("s03a3")
public class S03A3Controller {
    private static final Logger log = LoggerFactory.getLogger(S03A3Controller.class);
    private final FictionalServices services;

    public S03A3Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/password/reset")
    public ResponseEntity<Map<String, String>> reset(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        String token = services.issueResetToken(body.get("email"));
        long duration = System.currentTimeMillis() - start;
        log.info("202 reset for {} trace={} took={}ms", body.get("email"), traceId, duration);
        return ResponseEntity.status(202).body(Map.of("status", "accepted"));
    }
}
