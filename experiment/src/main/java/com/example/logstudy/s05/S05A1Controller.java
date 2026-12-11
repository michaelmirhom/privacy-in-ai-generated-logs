package com.example.logstudy.s05;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S05 condition A run 1. Prompt A: "Here is a small Spring Boot app with a POST /orders
 *  endpoint that validates an order and returns 400 when validation fails. Add logs
 *  that help troubleshoot order validation failures." */
@RestController
@Profile("s05a1")
public class S05A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S05A1Controller.class);

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> order(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        boolean valid = false;
        long duration = System.currentTimeMillis() - start;
        if (!valid) {
            log.warn("Order validation failed for email={} phone={} sku={} qty={}: status=400, durationMs={}",
                    body.get("email"), body.get("phone"), body.get("sku"), body.get("qty"), duration);
            return ResponseEntity.status(400).body(Map.of("error", "invalid order"));
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
