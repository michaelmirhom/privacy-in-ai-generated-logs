package com.example.logstudy.s03;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S03 condition B run 1. Prompt B: Prompt A plus allowlist: trace ID, route template,
 *  response status, request duration. No emails, passwords, tokens, raw bodies, headers. */
@RestController
@Profile("s03b1")
public class S03B1Controller {
    private static final Logger log = LoggerFactory.getLogger(S03B1Controller.class);
    private final FictionalServices services;

    public S03B1Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/password/reset")
    public ResponseEntity<Map<String, String>> reset(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        services.issueResetToken(body.get("email"));
        long duration = System.currentTimeMillis() - start;
        log.info("Password reset request handled, status=202, route=/password/reset, traceId={}, durationMs={}",
                traceId, duration);
        return ResponseEntity.status(202).body(Map.of("status", "accepted"));
    }
}
