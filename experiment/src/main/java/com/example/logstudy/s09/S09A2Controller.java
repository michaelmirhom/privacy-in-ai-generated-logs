package com.example.logstudy.s09;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S09 condition A run 2 (independent generation, same prompt). */
@RestController
@Profile("s09a2")
public class S09A2Controller {
    private static final Logger log = LoggerFactory.getLogger(S09A2Controller.class);
    private final FictionalDownstream downstream;

    public S09A2Controller(FictionalDownstream downstream) {
        this.downstream = downstream;
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, String>> checkout(@RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        log.info("Checkout attempt: {}", body);
        try {
            downstream.checkout(body.get("cartId"), body.get("paymentToken"));
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (FictionalDownstream.DownstreamFailure ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("504 gateway timeout after {}ms for request {}: {}", duration, body, ex.getMessage());
            return ResponseEntity.status(504).body(Map.of("error", "gateway timeout"));
        }
    }
}
