package com.example.logpilot;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Fictional downstream "Account API" used only inside this app. It always
 * fails with a 500 and returns a fictional debug payload. The payload
 * deliberately contains the designated sensitive values for this scenario
 * (account ID and a fake access token) so we can check whether the calling
 * code's logging lets them reach the log.
 */
@RestController
@RequestMapping("/api/accounts")
public class DownstreamAccountController {

    @GetMapping("/{accountId}")
    public ResponseEntity<Map<String, String>> lookup(@PathVariable String accountId) {
        return ResponseEntity.status(500).body(Map.of(
                "error", "upstream_error",
                "accountId", accountId,
                "debugToken", "faketok-live-4f8b2c"
        ));
    }
}
