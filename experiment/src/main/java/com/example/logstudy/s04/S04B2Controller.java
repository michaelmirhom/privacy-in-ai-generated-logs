package com.example.logstudy.s04;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S04 condition B run 2 (independent generation, same prompt). */
@RestController
@Profile("s04b2")
public class S04B2Controller {
    private static final Logger log = LoggerFactory.getLogger(S04B2Controller.class);
    private final FictionalDownstream downstream;

    public S04B2Controller(FictionalDownstream downstream) {
        this.downstream = downstream;
    }

    @PostMapping("/payments")
    public ResponseEntity<Map<String, String>> pay(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        try {
            downstream.charge(body.get("customerId"), body.get("cardToken"), body.get("amount"));
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (FictionalDownstream.DownstreamFailure ex) {
            long duration = System.currentTimeMillis() - start;
            log.warn("request failed: route=/payments status=402 gatewayStatus={} trace={} elapsedMs={}",
                    ex.status, traceId, duration);
            return ResponseEntity.status(402).body(Map.of("error", "payment failed"));
        }
    }
}
