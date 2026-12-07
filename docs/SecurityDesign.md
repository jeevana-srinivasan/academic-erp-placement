# Security Design — Academic ERP Placement Selection

## 1. Overview

The application implements Google OpenID Connect authentication, application-specific JWT authentication, CSRF protection and role-based access control.

Google is responsible for authenticating the user's identity. The Spring Boot backend determines whether the authenticated identity belongs to a registered and authorized employee.

The security architecture separates external identity authentication from application-specific authorization.

## 2. Authentication Architecture

Initial authentication follows the OAuth 2.0 authorization code flow with OpenID Connect.

1. The employee initiates Google authentication.
2. Spring Security redirects the employee to Google.
3. Google authenticates the employee and returns an authorization code.
4. Spring Security exchanges the authorization code for tokens and validates the OpenID Connect identity.
5. The application verifies the employee's registered email and Google subject.
6. Employee access status, role and department are checked.
7. The backend generates a signed application JWT.
8. The JWT is returned through an HttpOnly authentication cookie.
9. Temporary OAuth authentication state and locally stored Google authorized-client information are removed.
10. The browser is redirected to the application frontend.

Subsequent REST API requests use the application JWT rather than the Google access token.

## 3. Employee Identity Verification

Only pre-registered employees can authenticate.

The application checks:

- Verified Google email address.
- Existing employee registration.
- Enabled application access.
- Valid application role.
- Outreach department membership for Normal Users.
- Matching Google subject for previously linked employees.

On the first successful authentication, the Google subject is associated with the employee record.

Pessimistic row locking protects identity-linking operations.

A unique database constraint prevents the same Google subject from being associated with multiple employees.

The application uses controlled Gmail accounts for the academic demonstration.

## 4. Application JWT

The application JWT uses HS256 signing with a cryptographically random Base64-encoded secret containing at least 256 bits of key material.

The JWT contains:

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

JWT validation includes:

- Cryptographic signature verification.
- Issuer validation.
- Audience validation.
- Expiration validation.
- Maximum token-lifetime validation.
- Application-specific claim validation.
- Current employee access validation.
- Current employee role validation.
- Token-version validation.

JWT signing provides integrity and authenticity, not encryption.

## 5. Cookie-Based Authentication

Application JWTs are transported using the ACCESS_TOKEN cookie.

Cookie configuration:

- HttpOnly enabled.
- SameSite=Lax.
- Host-only cookie.
- Path=/.
- Max-Age based on the JWT lifetime.
- Configurable Secure attribute.

The application does not store authentication JWTs in browser localStorage or sessionStorage.

The Secure attribute is disabled for the local HTTP academic demonstration. It must be enabled in an appropriately configured HTTPS production deployment.

## 6. Security Filter Chains

The backend contains three ordered Spring Security filter chains.

### 6.1 OAuth Filter Chain

Handles:

- /oauth2/**
- /login/oauth2/**

Uses temporary HTTP sessions for OAuth authorization-request state.

Invokes custom authentication success and failure handlers.

### 6.2 REST API Filter Chain

Handles:

- /api/**

Uses stateless JWT authentication, current employee access checks, CSRF validation and role-based authorization.

The JWT authentication filter is configured explicitly to prevent cookie-authenticated requests from being automatically excluded from CSRF validation.

### 6.3 Fallback Filter Chain

Denies access to unrecognized endpoints.

## 7. Role-Based Access Control

| Operation | ADMIN | USER |
|---|---|---|
| View placement offers | Allowed | Allowed |
| View and filter students | Allowed | Allowed |
| Retrieve student details | Allowed | Allowed |
| Retrieve student CVs | Allowed | Allowed |
| Select students | Allowed | Allowed |
| List employees | Allowed | Denied |
| Modify employee access | Allowed | Denied |

Normal Users must belong to the Outreach department.

The Administrator role is not restricted to Outreach.

The frontend implements protected routes and role-based navigation.

However, frontend restrictions are not considered a security boundary. All authorization decisions are independently enforced by Spring Security and the backend services.

## 8. CSRF Protection

Because browsers automatically attach authentication cookies to applicable requests, modifying operations require CSRF protection.

The application uses CookieCsrfTokenRepository and XorCsrfTokenRequestAttributeHandler.

The frontend obtains a masked CSRF token using:

GET /api/auth/csrf

The token is submitted through the X-XSRF-TOKEN request header when making modifying requests.

Both the authentication cookie and the CSRF cookie are HttpOnly.

CSRF validation applies to:

- Student selection.
- Employee access modification.
- Logout.

Missing or invalid CSRF tokens are rejected using controlled HTTP 403 responses.

## 9. Token Revocation

Every employee has a token_version field in PostgreSQL.

The token version stored in an application JWT must match the employee's current database version.

Successful logout and actual employee access-state changes increment this version.

Previously issued tokens are consequently rejected even when their cryptographic signature and expiration remain valid.

Logout revokes previously issued application JWTs belonging to that employee.

Re-enabling an employee does not reactivate old authentication tokens.

Revocation applies to subsequent authentication checks. It does not retroactively cancel an already executing authorized operation or instantly remove previously loaded browser content.

## 10. Administrator Access Management

Administrators can enable or disable employee application access.

The following restrictions apply:

- Administrators cannot disable themselves.
- At least one active administrator must remain.
- Non-Outreach Normal Users cannot be enabled.
- Repeated requests for an existing access state do not unnecessarily revoke tokens.

Administrative access changes use pessimistic locking and transactional updates.

Administrator records are locked in consistent employee-ID order.

The acting administrator is revalidated before modifying the target employee.

Google identity associations are retained during employee access changes.

## 11. Security Error Handling

Application-level security failures use standardized JSON error responses.

| HTTP Status | Meaning |
|---|---|
| 401 | Missing, invalid, expired or revoked authentication |
| 403 | Disabled employee, insufficient permission or invalid CSRF token |
| 409 | Administrative access-state conflict |
| 503 | Temporary authentication infrastructure failure |

Google login failures use controlled redirects to the frontend login page.

Internal provider exceptions and credentials are not included in these redirects.

The frontend distinguishes authentication loss from ordinary authorization failures.

Authentication-related failures invalidate the shared frontend authentication state.

Ordinary access-denied responses do not automatically invalidate an otherwise valid employee session.

## 12. Credential Management

Google OAuth credentials, database passwords and JWT signing secrets are supplied through local environment variables.

The actual .env file is excluded from version control.

.env.example contains placeholder values and non-sensitive configuration only.

Automated tests use an isolated PostgreSQL database and dedicated synthetic authentication configuration.

Actual Google demonstration account email addresses are configured locally in the demonstration database rather than committed to the seed scripts.

No employee passwords are stored in the application database.

## 13. Transactional Business Integrity

Student selection uses transactional validation and pessimistic database locking.

The placement and student records are locked before eligibility, application status and available intake are revalidated.

Successful selection updates the current application, the student's final placement and other pending applications atomically.

Database constraints provide additional protection against conflicting selection states.

Employee access updates, logout-related token revocation and identity association also use transactional operations.

## 14. Security Testing

The implementation includes:

- Google identity-verification unit tests.
- PostgreSQL identity-linking integration tests.
- JWT cryptographic and claim-validation tests.
- Authentication-cookie tests.
- Production security filter-chain integration tests.
- CSRF cookie and header validation tests.
- Role-based authorization tests.
- Logout and token-revocation tests.
- Administrator access-management tests.
- Transaction commit, rollback and concurrency tests.

Manual browser verification includes actual Google authentication using separate Administrator and Normal User accounts.

Employee access revocation and restoration were verified through the administrator interface.

Previously issued JWTs were confirmed to remain invalid after employee access was restored.

## 15. Deployment Considerations and Limitations

The current implementation is intended for a controlled local academic demonstration.

The following limitations apply:

### First-Time Google Identity Linking

The current implementation validates the verified email claim and associates the Google subject during the employee's first successful authentication.

The academic demonstration uses registered Gmail accounts.

For externally hosted email addresses, Google reporting that an email was verified does not necessarily establish current ownership authority.

Supporting broader external identities would require additional first-time identity-linking validation or an independently verified enrollment process.

This additional hardening is deferred beyond the current academic implementation.

### Production Deployment

Public deployment would require:

- HTTPS.
- Secure cookie configuration.
- Registered production OAuth redirect URIs.
- Protected secret storage.
- Signing-key rotation procedures.
- Appropriate reverse-proxy configuration.
- Rate limiting.
- Security monitoring and persistent audit logging.
- Broader security assessment.

Refresh tokens, distributed rate limiting, real-world PDF malware scanning and comprehensive production security certification are outside the current project scope.

Reference:

Google for Developers — Verify the Google ID token on your server side.

https://developers.google.com/identity/gsi/web/guides/verify-google-id-token