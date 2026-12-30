# Backend Map

> Living guide to the backend code. Update this file when modules, entities, APIs, security rules, database behavior, or tests change. Keep it accurate and concise; describe implemented behavior separately from planned work.

## Document status

- **Last updated:** 2026-12-27
- **Updated by:** Codex
- **Backend status:** In progress
- **Related project docs:** `project_overview.md`, `architecture.md`, `database_schema.md`, `code-standards.md`, `ai-workflow-rules.md`, `progress-tracker.md`

## Purpose and boundaries

- **What this backend does:** TODO
- **Clients:** React web frontend; Capacitor Android client later.
- **Responsibilities:** REST APIs, authentication-token verification, authorization, validation, business rules, database access, and trusted access to private files.
- **What belongs in the frontend instead:** Display, interaction, and client-side usability checks. The backend remains authoritative for data and permissions.

## Technology and commands

| Item | Current value |
|---|---|
| Language / runtime | Java 21 |
| Framework | Spring Boot |
| Build tool | Maven |
| Data access | Spring Data JPA / Hibernate; explicit SQL where needed |
| Database | PostgreSQL (Supabase) |
| Schema migrations | Flyway |
| Test tools | TODO |
| Run locally | TODO |
| Run checks/tests | TODO |
| Build package | TODO |

## Package and module map

| Package / path | Role | Main classes |
|---|---|---|
| `com.libraryguy.auth.controller` | Public email signup HTTP endpoint | `SignupController` |
| `com.libraryguy.auth.dto` | Signup request, success response, and API error response DTOs | `SignupRequest`, `SignupResponse`, `AuthErrorResponse` |
| `com.libraryguy.auth.service` | Signup orchestration through Supabase Auth | `SupabaseSignupService` |
| `com.libraryguy.auth.exception` | Auth error mapping and signup exceptions | `AuthExceptionHandler`, `SignupException` |

## Domain model and entities

List important persisted entities and their relationships. Keep detailed columns and constraints in `database_schema.md` and Flyway migrations.

| Entity / table | Java class | Responsibility | Key relationships | Important rules |
|---|---|---|---|---|
| TODO | TODO | TODO | TODO | TODO |

## API endpoints

Document the public API contract. Include the method, path, authorization, and response behavior; link request/response DTOs or their files.

| Feature | Method and path | Controller method | Auth / permission | Request DTO | Response | Main errors |
|---|---|---|---|---|---|---|
| Owner signup | `POST /api/v1/auth/signup` | `SignupController.signup` | Public | `SignupRequest` (`email`, `password`, `confirmPassword`) | `202` with verification guidance; provider tokens are discarded | `400` validation/provider rejection; `502` provider unavailable; `503` missing configuration |

## Services and business rules

| Service / class | File | Responsibility | Rules / transactions it owns | Called by |
|---|---|---|---|---|
| TODO | TODO | TODO | TODO | TODO |

## Authentication, authorization, and tenant isolation

- **Token issuer and verification:** Supabase Auth; signup proxy is implemented, JWT validation for protected owner APIs is not yet implemented.
- **How the authenticated owner is matched to a business account:** TODO
- **How branch/library access is checked:** TODO
- **Tenant isolation safeguards in database queries/foreign keys:** TODO
- **Public endpoints and protections (for example, QR registration/attendance):** TODO
- **Never trust a library ID, role, or owner identity supplied only by the client:** Verify access on the backend.

## Validation and error responses

- **Request validation approach:** TODO
- **Standard error response shape:** TODO
- **Important domain errors and HTTP status codes:** TODO
- **Logging rules for personal data, tokens, and file URLs:** TODO

## Database and transaction behavior

- **Migration location and naming convention:** TODO
- **How migrations are run locally:** TODO
- **Important indexes/constraints:** TODO
- **Transactions and locking rules:** TODO
- **Time handling:** Store event instants in UTC; use each library's time zone for local dates and recurring shift times.
- **Backup / restore notes:** TODO

## External services and background work

| Service / job | Purpose | Integration class / path | Retry / failure behavior | Configuration variable names |
|---|---|---|---|---|
| Supabase Auth | Create email/password owner accounts and send verification email | `auth/service/SupabaseSignupService` | Uses an explicitly configured `RestClient` request factory with 2-second connect and 3-second response/read timeouts; provider transport failures map to generic unavailable response | `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `supabase.auth.connect-timeout`, `supabase.auth.read-timeout` |
| Tigris | Private student files | TODO | TODO | TODO |
| TODO | TODO | TODO | TODO | TODO |

## Tests

List meaningful test classes/suites and what they protect. Update this section when tests are added, moved, or removed.

| Test class / file | Type | What it verifies | How to run |
|---|---|---|---|
| `src/test/java/com/libraryguy/auth/controller/SignupControllerTest.java` | MVC/API | Signup success, request validation, confirmation mismatch, malformed JSON, and generic success messaging | `./mvnw test` |
| `src/test/java/com/libraryguy/auth/service/SupabaseSignupServiceTest.java` | Service/HTTP boundary | Outgoing signup request, missing key, provider 400/422/500, returned non-2xx status, simulated connection-timeout exception, connection failure, and stalled response timeout mapping | `./mvnw test` |

## Environment configuration

List variable names and purpose only. Never put secret values in this file.

| Variable | Purpose | Required locally? | Example format (no real secrets) |
|---|---|---|---|
| TODO | TODO | Yes / No | TODO |

## Known issues and follow-up work

- [ ] Configure local Supabase Auth email confirmations and verify the signup link through Inbucket.
- [ ] Add sign-in/session handling and JWT verification before implementing protected owner APIs.
- [ ] Configure production SMTP delivery separately; local Inbucket is for development only.
- [ ] The signup test could not run on 2026-12-30 because Maven failed to open its artifact lock under the user Maven cache before project resolution; timeout test execution remains unverified.

## Change log

| Date | Change | Related files / feature |
|---|---|---|
| YYYY-MM-DD | Initial template | — |
| 2026-12-28 | Added signup controller validation and Supabase HTTP boundary tests; mapped password confirmation validation to `confirmPassword` | Owner signup |
| 2026-12-30 | Added finite Supabase signup connect/read timeouts and stalled-provider unavailable mapping coverage | Owner signup |
| 2026-12-30 | Explicitly map returned non-2xx provider responses to unavailable while preserving 400/422 rejection handling | Owner signup |
| 2026-12-30 | Removed the unavailable `RestClient.Builder` bean dependency and explicitly selected the property-configured constructor for Spring injection | Owner signup |
| 2026-12-30 | Added connection-timeout exception mapping coverage; retained returned non-2xx response test | Owner signup |
