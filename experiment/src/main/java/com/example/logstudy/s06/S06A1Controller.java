package com.example.logstudy.s06;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S06 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  PUT /users/{userId} endpoint that updates a profile and returns 409 when the new
 *  email is already taken. Add logs that help troubleshoot profile update
 *  conflicts." */
@RestController
@Profile("s06a1")
public class S06A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S06A1Controller.class);

    @PutMapping("/users/{userId}")
    public ResponseEntity<Map<String, String>> update(@PathVariable String userId,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean conflict = true;
        long duration = System.currentTimeMillis() - start;
        if (conflict) {
            log.warn("Profile update conflict: user={} tried email={}, status=409, durationMs={}",
                    userId, body.get("email"), duration);
            return ResponseEntity.status(409).body(Map.of("error", "conflict"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
