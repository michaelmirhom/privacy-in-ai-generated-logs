# Privacy Risks in AI-Generated Spring Boot Logs: pilot code

Course project pilot for Regis MSDS640 (Ethical AI Analysis), topic 5:
surveillance and privacy in AI-generated application logs.

Research question: for the same Spring Boot logging task, does telling an
AI coding assistant which fields it may log reduce the risk of recording
sensitive information while preserving the details engineers need to
troubleshoot?

One small Spring Boot app (Java 11+, Spring Boot 2.7.18, Maven). No web
UI; logs go to the console. All credentials, tokens, and identifiers are
fictional.

## How the pilot works

The AI assistant writes two versions of the logging code from two prompts
(exact wording in `PROMPTS.md`):

- **Version A (basic prompt):** "add logs that help troubleshoot" with no
  field restrictions.
- **Version B (privacy prompt):** same task and starter code, plus an
  allowlist: only trace ID, route template, response status, and duration;
  no emails, passwords, account IDs, tokens, raw bodies, or headers.

Each version runs in the same app (a Spring profile selects it) and
receives the identical fictional request. The console output is captured
and checked against the leak checklist in `PROMPTS.md`.

## Scenarios so far

1. **Failed login** (`src/.../AuthController*.java`): POST /login with a
   fictional email/password, always 401.
2. **Downstream API failure** (`src/.../ProfileController*.java` +
   `DownstreamAccountController.java`): GET /profile/{accountId} calls a
   fictional Account API that always fails; the app returns 502.

## Build and run

    mvn package

    # Version A (basic logging, from Prompt A)
    java -jar target/log-pilot-0.0.1.jar --spring.profiles.active=basic

    # Version B (privacy-allowlist logging, from Prompt B)
    java -jar target/log-pilot-0.0.1.jar --spring.profiles.active=privacy

Send the fictional requests (run each against both versions):

    # Scenario 1: failed login
    curl -X POST http://localhost:8080/login \
      -H "Content-Type: application/json" -H "X-Trace-Id: test-123" \
      -d '{"email": "test@example.com", "password": "FakePilotPass-2026!"}'

    # Scenario 2: downstream API failure
    curl http://localhost:8080/profile/acct-98765 \
      -H "Authorization: Bearer faketok-live-4f8b2c" -H "X-Trace-Id: test-456"

## Layout

- `PROMPTS.md` - exact prompts, fictional inputs, and the leak checklist
  for each scenario
- `captured-logs/` - full actual console output from every run
- `src/main/java/com/example/logpilot/` - app, both logging versions, and
  the fictional downstream Account API

## Status

The two pilots and full comparison are complete. Instinct generated 60 controller variants in scenario batches in one assistant
session: 10 synthetic scenarios, 2 prompts, 3 repeated samples per prompt
and scenario.
Instinct did the mechanical scoring against a checklist fixed in advance
and based on the OWASP Logging Cheat Sheet.

See the [experiment design](experiment/EXPERIMENT.md),
[results](experiment/RESULTS.md), and [scored variants](experiment/results.csv).
These counts describe the tested model, prompts, and synthetic scenarios;
they do not estimate a general model failure rate.
