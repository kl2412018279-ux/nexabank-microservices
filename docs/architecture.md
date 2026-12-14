# Target architecture (roadmap, not yet implemented)

Client -> API Gateway -> Customer / Account / Payment / Ledger / Fraud services

Payment -> transactional outbox -> Kafka -> Notification / Audit consumers

Identity: Keycloak (OIDC). Datastores: PostgreSQL per bounded context; Redis cache.

## Financial invariants
- Posted ledger journals are immutable and have equal debit and credit totals in one currency.
- Atomic posting and available-balance checks must share a safe transactional boundary.
- Idempotency keys must prevent duplicate payment execution.
- Retries and message replays must be safe; use outbox and inbox patterns.
- Reversals are new compensating journal entries, not deletion.

## Milestones
1. Persist journal entries with Flyway and PostgreSQL; test ACID/concurrency.
2. Account and customer services with explicit ownership and APIs.
3. Payment orchestration and idempotency; reconcile with ledger.
4. Keycloak and gateway; authorization tests.
5. Kafka outbox, fraud rules, notifications, audit.
6. Kubernetes/Helm, tracing, metrics, dashboards, load/failure tests.
