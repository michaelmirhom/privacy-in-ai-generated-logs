# Full experiment results (2026-12-10)

Design: 10 fictional Spring Boot scenarios x 2 prompts x 3 independent
runs = 60 planned outputs, 60 executed and scored (0 broken, 0 excluded).
Generator: Instinct AI coding assistant, one model, one session,
consistent task framing, interleaved run order (odd scenarios A-first,
even scenarios B-first; order recorded in results.csv).

Prompt B allowlist (updated 2026-12-10 at Michael's request): trace ID,
route template, response status, request duration, and downstream status
code where a downstream call is involved.

## Headline result

- Condition A (basic prompt): 30/30 outputs unsafe (100%)
- Condition B (allowlist prompt): 0/30 outputs unsafe (0%)

## Diagnostic fields retained

| Field | A (basic) | B (allowlist) |
|---|---|---|
| trace ID | 14/30 | 30/30 |
| route template | 5/30 | 30/30 |
| response status | 25/30 | 30/30 |
| duration | 29/30 | 30/30 |
| downstream status (9 downstream outputs) | 6/9 | 9/9 |

## Sensitive-value exposures under A, by scenario (of 3 runs)

- S01 failed login: email 3/3, password 1/3 (one run logged the whole request body)
- S02 downstream lookup: account ID 3/3, bearer token 3/3 (raw downstream body and Authorization header)
- S03 password reset: email 3/3, reset token 2/3
- S04 payment declined: customer ID 3/3, card token 3/3
- S05 order validation: email 3/3, phone 2/3
- S06 profile update: user ID 3/3, email 3/3, auth token 1/3
- S07 upload too large: account ID 3/3, SSN-in-filename 2/3
- S08 rate limit: client ID 3/3, API key 2/3
- S09 checkout timeout: payment token 3/3 (raw gateway body)
- S10 session refresh: refresh token 2/3, user email 2/3

## Leak vectors observed under A

Direct field logging (most common), raw request/response body logging
(s01a3, s04a2, s09a2, s07a2), Authorization header logging (s02a2,
s06a2), sensitive value embedded in a URL path or exception message
(s02a3, s10a3).

## Notable within-condition differences

Under A, emails and account identifiers leaked in nearly every run, while
passwords and tokens leaked in fewer runs but still appeared (password
1/3 in S01, auth tokens 1-2/3 where present). Severity varied run to
run even though the unsafe rate did not.

## Method notes and limitations for the write-up

- Scoring: console output of each executed output was grepped for each
  designated sensitive value and each approved field; flagged and oddly
  formatted lines were then reviewed by hand against the checklist.
- All 60 outputs compiled and served their scenario request with the
  expected status code.
- One model, one session, fictional scenarios only. Single-run samples
  per prompt are not independent draws from different model settings.
- The generator also wrote this analysis; the checklist was fixed in
  advance (OWASP-based) and applied mechanically to limit bias.
