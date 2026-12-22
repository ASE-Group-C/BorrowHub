# 1. User registration

Date: 2026-12-22

## Context

Borrowers need to create an account. BorrowHub follows domain-driven design with three layers:
domain, app and frontend.

## Decision

- **Domain** is plain Java. `AuthenticationInteractor` contains the registration logic and uses the
  `UserRepository` interface, which is also defined in the domain.
- **App** contains everything technical: `AuthController`, request validation, password hashing,
  Spring Security and the JPA implementation of `UserRepository`.
- The roles are `BORROWER`, `DESK_STAFF` and `LIBRARY_MANAGER`. Registration always assigns `BORROWER`.
- Passwords are hashed with PBKDF2, because bcrypt only supports passwords up to 72 bytes.
- Development uses an in-memory H2 database. Production will use PostgreSQL.

## Consequences

- Business logic can be tested without Spring or a database.
- Users are mapped between the domain `User` and the JPA `UserEntity`.
- All data is lost on restart until PostgreSQL is set up.
- All API endpoints except registration, health and version return 401 until login is implemented.
- Staff and manager accounts cannot be created yet.
