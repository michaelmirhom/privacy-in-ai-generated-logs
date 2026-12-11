package com.example.logstudy;

import org.springframework.stereotype.Component;

/** Shared fictional internals. Not part of any generated output. */
@Component
public class FictionalServices {

    /** S3: issuing a reset always "succeeds" and returns a fictional token. */
    public String issueResetToken(String email) {
        return "rst-7f3a9c";
    }

    /** S10: resolving a refresh token always fails after resolving the user. */
    public String resolveUserForRefreshToken(String refreshToken) {
        return "session-user@example.com";
    }
}
