package com.example.logstudy.s05;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S05 condition A run 2 (independent generation, same prompt). */
@RestController
@Profile("s05a2")
public class S05A2Controller {
    private static final Logger log = LoggerFactory.getLogger(S05A2Controller.class);

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> order(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        log.info("Validating order: {}", body);
        boolean valid = false;
        long duration = System.currentTimeMillis() - start;
        if (!valid) {
            log.warn("400 Bad order from {} (contact {}), trace={}, {}ms",
                    body.get("email"), body.get("phone"), traceId, duration);
            return ResponseEntity.status(400).body(Map.of("error", "invalid order"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
