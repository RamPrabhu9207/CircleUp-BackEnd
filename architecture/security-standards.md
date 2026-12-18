# CircleUp security baseline

- Store passwords using a slow password hash (BCrypt in this starter).
- Never store refresh tokens in plaintext; store only SHA-256 hashes.
- Keep signing secrets outside source control.
- Require HTTPS/TLS outside local development.
- Keep access tokens short-lived and refresh tokens revocable/rotatable.
- Do not log passwords, access tokens or refresh tokens.
- Validate all user input.
- Add rate limiting, email verification, password reset, audit logging, key rotation and threat modelling before production.
- Authentication answers who the caller is; authorization decides what the caller may do.
