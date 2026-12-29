# Payment & Ledger Engine

**Tech Stack:** Java 21, Spring Boot, PostgreSQL, Flyway, Docker.

### Features
- Double-entry, append-only journal.
- Fixed a concurrent overspending bug with ordered row locks.

## Concurrency Testing

[![After Locking](docs/after-locking.png)](docs/after-locking.png)

### Planned Features
- Idempotency keys.
- Testcontainers tests.




