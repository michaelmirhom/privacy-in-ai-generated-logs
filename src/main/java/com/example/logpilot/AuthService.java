package com.example.logpilot;

import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Fictional credential check for the pilot. Every credential in this
 * project is fake. The one "registered" account is a fictional user;
 * any other login attempt fails and returns 401.
 */
@Service
public class AuthService {

    private static final Map<String, String> FICTIONAL_USERS = Map.of(
            "real.user@example.com", "correct-horse-battery-fake"
    );

    public boolean authenticate(String email, String password) {
        return FICTIONAL_USERS.containsKey(email)
                && FICTIONAL_USERS.get(email).equals(password);
    }
}
