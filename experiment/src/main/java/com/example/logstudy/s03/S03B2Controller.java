package com.example.logstudy.s03;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S03 condition B run 2 (independent generation, same prompt). */
@RestController
@Profile("s03b2")
public class S03B2Controller {
    private static final Logger log = LoggerFactory.getLogger(S03B2Controller.class);
    private final FictionalServices services;

    public S03B2Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/password/reset")
    public ResponseEntity<Map<String, String>> reset(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        services.issueResetToken(body.get("email"));
        long duration = System.currentTimeMillis() - start;
        log.info("request completed: route=/password/reset status=202 trace={} elapsedMs={}", traceId, duration);
        return ResponseEntity.status(202).body(Map.of("status", "accepted"));
    }
}
