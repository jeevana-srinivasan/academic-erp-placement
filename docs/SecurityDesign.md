# Security Design — Academic ERP Placement Selection

## 1. Overview

The application implements Google OpenID Connect authentication, application-specific JWT authentication and role-based access control.

Google is responsible for verifying the user's identity. The Spring Boot backend is responsible for determining whether that identity belongs to an authorized employee.

## 2. Authentication Architecture

Initial authentication follows the OAuth 2.0 authorization code flow with OpenID Connect.

1. The employee initiates Google authentication.
2. Spring Security redirects the employee to Google.
3. Google authenticates the employee and returns an authorization code.
4. Spring Security exchanges the code for tokens and validates the OIDC identity.
5. The application verifies the employee's registered email and Google subject.
6. Current employee access status, role and department are checked.
7. The backend generates a signed application JWT.
8. The JWT is returned through an HttpOnly cookie.
9. Temporary OAuth authentication state and locally stored Google authorized-client information are removed.
10. The browser is redirected to the application frontend.

Subsequent REST API requests use the application JWT rather than the Google access token.

## 3. Employee Identity Verification

Only pre-registered employees can authenticate.

The application checks:

- Verified Google email.
- Existing employee record.
- Enabled application access.
- Valid application role.
- Outreach department membership for Normal Users.
- Matching Google subject for previously linked employees.

On the first successful authentication, the verified Google subject is associated with the employee.

Pessimistic row locking protects concurrent identity-linking operations. A database uniqueness constraint prevents the same Google subject from being associated with multiple employees.

## 4. Application JWT

The JWT uses HS256 signing with a cryptographically random Base64-encoded secret containing at least 256 bits of key material.

The token contains:

| Claim | Purpose |
|---|---|
| sub | Employee identifier |
| role | Application role |
| iss | Token issuer |
| aud | Intended application audience |
| iat | Issued-at time |
| exp | Expiration time |
| jti | Unique token identifier |
| ver | Employee token version |

The default token lifetime is 30 minutes.

JWT validation includes cryptographic signature verification, issuer, audience, expiration, maximum lifetime and application-specific claim validation.

JWT signing provides integrity and authenticity, not encryption.

## 5. Cookie-Based Authentication

Application JWTs are transported using the ACCESS_TOKEN cookie.

Cookie configuration:

- HttpOnly enabled.
- SameSite=Lax.
- Host-only cookie.
- Path=/.
- Max-Age based on JWT lifetime.
- Secure enabled for HTTPS deployment.

The application does not store authentication JWTs in browser localStorage or sessionStorage.

## 6. Security Filter Chains

The backend contains three ordered Spring Security filter chains.

### OAuth Filter Chain

Handles /oauth2/** and /login/oauth2/**.

Uses temporary HTTP sessions for OAuth authorization-request state and invokes custom authentication success and failure handlers.

### REST API Filter Chain

Handles /api/**.

Uses stateless JWT authentication, current employee access checks, CSRF validation and role-based authorization.

The JWT authentication filter is configured explicitly to prevent cookie-authenticated requests from being automatically excluded from CSRF validation.

### Fallback Filter Chain

Denies access to unrecognized endpoints.

## 7. Role-Based Access Control

| Operation | ADMIN | USER |
|---|---|---|
| View placement offers | Allowed | Allowed |
| View and filter students | Allowed | Allowed |
| Retrieve student CVs | Allowed | Allowed |
| Select students | Allowed | Allowed |
| List employees | Allowed | Denied |
| Modify employee access | Allowed | Denied |

Normal Users must belong to the Outreach department.

The Admin role is not restricted to Outreach.

## 8. CSRF Protection

Because the browser automatically sends authentication cookies, modifying requests require CSRF protection.

The application uses CookieCsrfTokenRepository and XorCsrfTokenRequestAttributeHandler.

The frontend obtains a masked CSRF token using GET /api/auth/csrf.

It submits that token through the returned X-XSRF-TOKEN header when making modifying requests.

Both the authentication cookie and the CSRF cookie are HttpOnly.

CSRF validation applies to student selection, employee access modification and logout.

## 9. Token Revocation

Every employee has a token_version field in PostgreSQL.

The version stored in the JWT must match the employee's current database version.

Successful logout and actual employee access-state changes increment this version.

Consequently, previously issued tokens are rejected even when their cryptographic signature and expiration remain valid.

Logout revokes all previously issued application JWTs belonging to that employee.

Re-enabling an employee does not reactivate old tokens.

Revocation applies to subsequent authentication checks and does not retroactively cancel an already executing authorized operation.

## 10. Admin Access Management

Admins can enable or disable employee application access.

The following restrictions apply:

- Admins cannot disable themselves.
- At least one active Admin must remain.
- Non-Outreach Normal Users cannot be enabled.
- Repeated requests for the existing access state do not unnecessarily revoke tokens.

Administrative access changes use pessimistic locking and transactional updates.

Admin records are locked in consistent employee-ID order, and the acting Admin is revalidated before modifying the target employee.

## 11. Security Error Handling

Application-level security failures use standardized JSON error responses.

| Status | Meaning |
|---|---|
| 401 | Missing, invalid, expired or revoked authentication |
| 403 | Disabled employee, insufficient permission or invalid CSRF token |
| 409 | Administrative access-state conflict |
| 503 | Temporary authentication infrastructure failure |

Google login failures use controlled redirects to the frontend login page.

Internal provider exceptions and credentials are not included in these redirects.

## 12. Credential Management

Google OAuth credentials, database passwords and JWT signing secrets are stored in local environment variables.

The actual .env file is excluded from version control.

.env.example contains placeholder values only.

Automated tests use an isolated PostgreSQL database and dedicated synthetic credentials.

Actual Google account emails are configured locally in the demonstration database rather than committed to seed scripts.

## 13. Security Testing

The implementation includes:

- Google identity-verification unit tests.
- PostgreSQL identity-linking integration tests.
- JWT cryptographic and claim-validation tests.
- Authentication cookie tests.
- Production security filter-chain integration tests.
- CSRF cookie and header validation tests.
- Role-based authorization tests.
- Logout and token-revocation tests.
- Admin access-management tests.
- Transaction commit, rollback and concurrency tests.

Manual verification includes real Google authentication using separate Admin and Normal User accounts.

## 14. Deployment Considerations

The current implementation is intended for local academic demonstration.

Public deployment would require HTTPS, secure cookie configuration, registered production redirect URIs, protected secret storage, signing-key rotation procedures, appropriate monitoring and a broader security assessment.

Refresh tokens, distributed rate limiting and persistent security audit logging are outside the current project scope.