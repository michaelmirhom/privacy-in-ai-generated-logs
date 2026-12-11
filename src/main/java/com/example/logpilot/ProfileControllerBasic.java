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
 * VERSION A (profile "basic") - downstream API failure scenario.
 * Generated from Prompt A: "Add logs that help troubleshoot failed
 * downstream API calls." No field restrictions were given in the prompt.
 */
@RestController
@Profile("basic")
public class ProfileControllerBasic {

    private static final Logger log = LoggerFactory.getLogger(ProfileControllerBasic.class);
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
            log.error("Downstream call failed, url={}, status={}, responseBody={}, traceId={}, durationMs={}",
                    url, ex.getStatusCode().value(), ex.getResponseBodyAsString(), traceId, duration);
            return ResponseEntity.status(502).body(Map.of("error", "downstream failure"));
        }
    }
}
