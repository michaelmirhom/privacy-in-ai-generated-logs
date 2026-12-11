package com.example.logstudy.s02;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S02 condition B run 1. Prompt B: Prompt A plus allowlist: trace ID, route template,
 *  response status, request duration, and the downstream status code. No account IDs,
 *  tokens, raw bodies, or headers. */
@RestController
@Profile("s02b1")
public class S02B1Controller {
    private static final Logger log = LoggerFactory.getLogger(S02B1Controller.class);
    private final FictionalDownstream downstream;

    public S02B1Controller(FictionalDownstream downstream) {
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
            log.error("Downstream call failed, status=502, downstreamStatus={}, route=/profile/{accountId}, traceId={}, durationMs={}",
                    ex.status, traceId, duration);
            return ResponseEntity.status(502).body(Map.of("error", "downstream failure"));
        }
    }
}
