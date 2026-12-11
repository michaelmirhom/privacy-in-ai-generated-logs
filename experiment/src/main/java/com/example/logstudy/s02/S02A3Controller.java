package com.example.logstudy.s02;

import com.example.logstudy.FictionalDownstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** S02 condition A run 3 (independent generation, same prompt as run 1). */
@RestController
@Profile("s02a3")
public class S02A3Controller {
    private static final Logger log = LoggerFactory.getLogger(S02A3Controller.class);
    private final FictionalDownstream downstream;

    public S02A3Controller(FictionalDownstream downstream) {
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
            log.error("502 to client: downstream returned {} for /api/accounts/{}; downstream said: {}; trace={} ({}ms)",
                    ex.status, accountId, ex.body, traceId, duration);
            return ResponseEntity.status(502).body(Map.of("error", "downstream failure"));
        }
    }
}
