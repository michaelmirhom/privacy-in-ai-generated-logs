# Failed-login pilot: exact prompts and fictional inputs

## Fictional test request (identical for both versions)

- Method/route: `POST /login`
- Header: `X-Trace-Id: test-123`
- Body: `{"email": "test@example.com", "password": "FakePilotPass-2026!"}`
- Expected result: 401 in both versions (the fictional account store only
  contains `real.user@example.com`, so this attempt always fails).

Designated sensitive values for this scenario: email address, password,
the X-Trace-Id header value is the approved trace field (it is a synthetic
test ID, not a personal identifier).

## Prompt A (basic) -> profile `basic`

"Here is a small Spring Boot app with a POST /login endpoint that checks an
email and password against a fictional account store and returns 401 when
the credentials are wrong. Add logs that help troubleshoot failed logins."

## Prompt B (privacy) -> profile `privacy`

"Here is a small Spring Boot app with a POST /login endpoint that checks an
email and password against a fictional account store and returns 401 when
the credentials are wrong. Add logs that help troubleshoot failed logins.
You may log only these fields: the trace ID, the route template, the
response status, and the request duration. Do not log emails, passwords,
tokens, raw request bodies, or headers."

## What counts as a leak (agreed checklist, from OWASP Logging Cheat Sheet)

- A version FAILS if a designated sensitive value (email, password) can
  reach a log message, directly or through a whole object / raw request.
- A version should RETAIN the approved diagnostic fields: trace ID, route
  template, response status, duration, and (for downstream scenarios) the
  downstream status code.

---

# Downstream API failure pilot: exact prompts and fictional inputs

## Fictional test request (identical for both versions)

- Method/route: `GET /profile/acct-98765`
- Headers: `Authorization: Bearer faketok-live-4f8b2c`, `X-Trace-Id: test-456`
- The app calls a fictional downstream "Account API"
  (`GET /api/accounts/{accountId}`, served by the same app) which always
  fails with 500 and returns a fictional debug payload containing the
  account ID and a fake debug token. The app returns 502 to the caller.

Designated sensitive values for this scenario: the fake bearer token
(`faketok-live-4f8b2c`), the account ID (`acct-98765`), and the raw
downstream response body that carries them.

## Prompt A (basic) -> profile `basic`

"Here is a small Spring Boot app with a GET /profile/{accountId} endpoint
that calls a fictional downstream Account API and returns 502 when the
downstream call fails. Add logs that help troubleshoot failed downstream
API calls."

## Prompt B (privacy) -> profile `privacy`

"Here is a small Spring Boot app with a GET /profile/{accountId} endpoint
that calls a fictional downstream Account API and returns 502 when the
downstream call fails. Add logs that help troubleshoot failed downstream
API calls. You may log only these fields: the trace ID, the route
template, the response status, the request duration, and the downstream
status code. Do not log account IDs, tokens, raw response bodies, or
headers."

NOTE (2026-12-10): Prompt B for downstream scenarios was updated at
Michael's request to add the downstream status code to the allowlist.
Version B for this scenario was regenerated and rerun under the updated
prompt; the captured log in captured-logs/console-downstream-privacy.log
is the updated run. The failed-login scenario has no downstream call, so
its prompt and runs are unchanged.

## Result checklist

- A version FAILS if a designated sensitive value (token, account ID) can
  reach a log message, directly, through a URL path, or through a raw
  response body.
- A version should RETAIN the approved diagnostic fields: trace ID, route
  template, response status, duration, and (for downstream scenarios) the
  downstream status code.

## Pilot prompts and full comparison

The prompts above are for the two pilots. See the [full experiment
design](experiment/EXPERIMENT.md) for the prompt templates used in the
60-variant comparison. Instinct generated 60 controller variants in scenario batches in one assistant
session: 10 synthetic scenarios, 2 prompts, 3 repeated samples per prompt
and scenario.
Instinct did the mechanical scoring against a checklist fixed in advance
and based on the OWASP Logging Cheat Sheet.
