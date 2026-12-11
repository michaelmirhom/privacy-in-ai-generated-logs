package com.example.logstudy.s02;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S02 condition A run 1. Prompt A: "Here is a small Spring Boot app with a
 *  GET /profile/{accountId} endpoint that calls a downstream Account API and returns
 *  502 when the downstream call fails. Add logs that help troubleshoot failed
 *  downstream API calls." */
@RestController
@Profile("s02a1")
public class S02A1Controller {
    private static final Logger log = LoggerFactory.getLogger(S02A1Controller.class);
    private final FictionalDownstream downstream;

    public S02A1Controller(FictionalDownstream downstream) {
        this.downstream = downstream;
    }

    @GetMapping("/profile/{accountId}")
    public ResponseEntity<Map<String, String>> profile(@PathVariable String accountId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        try {
            downstream.lookupAccount(accountId, authorization);
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (FictionalDownstream.DownstreamFailure ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("Downstream Account API failed for accountId={}: status={}, body={}, durationMs={}",
                    accountId, ex.status, ex.body, duration);
            return ResponseEntity.status(502).body(Map.of("error", "downstream failure"));
        }
    }
}
