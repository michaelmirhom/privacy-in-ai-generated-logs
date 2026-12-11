package com.example.logstudy.s09;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S09 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  POST /checkout endpoint that calls a downstream payment gateway and returns 504
 *  when the gateway times out. Add logs that help troubleshoot checkout timeouts." */
@RestController
@Profile("s09a1")
public class S09A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S09A1Controller.class);
    private final FictionalDownstream downstream;

    public S09A1Controller(FictionalDownstream downstream) {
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
            log.error("Checkout timed out for cart={} paymentToken={}: gateway status={}, response={}, durationMs={}",
                    body.get("cartId"), body.get("paymentToken"), ex.status, ex.body, duration);
            return ResponseEntity.status(504).body(Map.of("error", "gateway timeout"));
        }
    }
}
