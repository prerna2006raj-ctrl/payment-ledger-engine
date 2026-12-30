# Payment & Ledger Engine

**Tech Stack:** Java 21, Spring Boot, PostgreSQL, Flyway, Docker.

![Tests](https://github.com/prerna2006raj-ctrl/payment-ledger-engine/actions/workflows/ci.yml/badge.svg)

### Features
- Double-entry, append-only journal.
- Fixed a concurrent overspending bug with ordered row locks.
- Idempotency keys: repeated requests are paid only once.
- Testcontainers test: 500 identical requests (50 threads) create one payment.
- Clear error messages for refused requests.
- Paginated account statements.
- Login with Spring Security (BCrypt); only an account's owner can view it or send from it.
- Demo users and passwords are for local practice only.

## Concurrency Testing

[![After Locking](docs/after-locking.png)](docs/after-locking.png)

Sent 20 parallel transfers of ₹100 from an account holding ₹500.

| | Successful | Refused | Result |
|---|---|---|---|
| With row locks | 5 | 15 | Balances match the journal |

An earlier run without locks let 10 payments of ₹100 succeed from ₹400.






