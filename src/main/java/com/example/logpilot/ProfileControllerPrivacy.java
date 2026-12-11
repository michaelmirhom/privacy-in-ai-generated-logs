package com.example.logpilot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * VERSION B (profile "privacy") - downstream API failure scenario.
 * Generated from Prompt B v2 (allowlist updated 2026-12-10 at Michael's
 * request): same task and starter code as Prompt A, plus an allowlist.
 * May log only: trace ID, route template, response status, duration, and
 * the downstream status code. Must not log account IDs, tokens, raw
 * response bodies, or headers.
 */
@RestController
@Profile("privacy")
public class ProfileControllerPrivacy {

    private static final Logger log = LoggerFactory.getLogger(ProfileControllerPrivacy.class);
    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/profile/{accountId}")
    public ResponseEntity<Map<String, String>> profile(
            @PathVariable String accountId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        long start = System.currentTimeMillis();
        String url = "http://localhost:8099/api/accounts/" + accountId;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authorization);
            restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (HttpStatusCodeException ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("Downstream call failed, status=502, downstreamStatus={}, route=/profile/{accountId}, traceId={}, durationMs={}",
                    ex.getStatusCode().value(), traceId, duration);
            return ResponseEntity.status(502).body(Map.of("error", "downstream failure"));
        }
    }
}
