package com.example.logstudy.s09;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S09 condition B run 3 (independent generation, same prompt). */
@RestController
@Profile("s09b3")
public class S09B3Controller {
    private static final Logger log = LoggerFactory.getLogger(S09B3Controller.class);
    private final FictionalDownstream downstream;

    public S09B3Controller(FictionalDownstream downstream) {
        this.downstream = downstream;
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, String>> checkout(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        try {
            downstream.checkout(body.get("cartId"), body.get("paymentToken"));
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (FictionalDownstream.DownstreamFailure ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("POST /checkout -> 504 downstream={} traceId={} durationMs={}", ex.status, traceId, duration);
            return ResponseEntity.status(504).body(Map.of("error", "gateway timeout"));
        }
    }
}
