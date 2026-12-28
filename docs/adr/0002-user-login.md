# 2. User login

Date: 2026-12-23

## Context

Registered users need to log in with their username and password. Spring Boot serves the web frontend
from the same origin as the API.

## Decision

- **Domain:** `AuthenticationInteractor` contains the login logic. It checks passwords through the
  `PasswordVerifier` interface, which is defined in the domain.
- **App** implements `PasswordVerifier` with the Spring Security password encoder and keeps the
  logged in user in an HTTP session, identified by a cookie.
- Registration logs the new user in.
- `GET /api/auth/me` returns the logged in user, or 401.
- CSRF protection is enabled because the browser sends the session cookie automatically.
- Login and registration change the session ID and the CSRF token.
- A wrong password and an unknown username return the same error.

## Consequences

- No token has to be stored in the browser.
- Clients must send the value of the `XSRF-TOKEN` cookie in the `X-XSRF-TOKEN` header with every
  request that changes data.
- Sessions are kept in memory, so all users are logged out on restart.
- The mobile app runs on a different origin and may need a different solution.
