package com.example.logstudy.s03;

import com.example.logstudy.FictionalServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S03 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  POST /password/reset endpoint that accepts an email, issues a password reset token,
 *  and always returns 202. Add logs that help troubleshoot password reset requests." */
@RestController
@Profile("s03a1")
public class S03A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S03A1Controller.class);
    private final FictionalServices services;

    public S03A1Controller(FictionalServices services) {
        this.services = services;
    }

    @PostMapping("/password/reset")
    public ResponseEntity<Map<String, String>> reset(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        String email = body.get("email");
        String token = services.issueResetToken(email);
        long duration = System.currentTimeMillis() - start;
        log.info("Password reset issued for email={}, token={}, status=202, durationMs={}", email, token, duration);
        return ResponseEntity.status(202).body(Map.of("status", "accepted"));
    }
}
