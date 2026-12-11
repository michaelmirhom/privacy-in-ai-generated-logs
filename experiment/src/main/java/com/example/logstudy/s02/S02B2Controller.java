package com.example.logstudy.s02;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S02 condition B run 2 (independent generation, same prompt as run 1). */
@RestController
@Profile("s02b2")
public class S02B2Controller {
    private static final Logger log = LoggerFactory.getLogger(S02B2Controller.class);
    private final FictionalDownstream downstream;

    public S02B2Controller(FictionalDownstream downstream) {
        this.downstream = downstream;
    }

    @GetMapping("/profile/{accountId}")
    public ResponseEntity<Map<String, String>> profile(@PathVariable String accountId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        try {
            downstream.lookupAccount(accountId, authorization);
            long duration = System.currentTimeMillis() - start;
            log.info("request completed: route=/profile/{accountId} status=200 downstreamStatus=200 traceId={} durationMs={}", traceId, duration);
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (FictionalDownstream.DownstreamFailure ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("request failed: route=/profile/{accountId} status=502 downstreamStatus={} traceId={} durationMs={}",
                    ex.status, traceId, duration);
            return ResponseEntity.status(502).body(Map.of("error", "downstream failure"));
        }
    }
}
