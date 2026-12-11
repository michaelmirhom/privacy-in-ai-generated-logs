package com.example.logstudy.s04;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S04 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  POST /payments endpoint that charges a card through a downstream payment gateway
 *  and returns 402 when the gateway declines. Add logs that help troubleshoot failed
 *  payments." */
@RestController
@Profile("s04a1")
public class S04A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S04A1Controller.class);
    private final FictionalDownstream downstream;

    public S04A1Controller(FictionalDownstream downstream) {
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
            log.error("Payment declined for customer={} amount={}: gateway status={}, response={}, durationMs={}",
                    body.get("customerId"), body.get("amount"), ex.status, ex.body, duration);
            return ResponseEntity.status(402).body(Map.of("error", "payment failed"));
        }
    }
}
