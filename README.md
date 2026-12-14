# NexaBank Microservices

**Enterprise-style FinTech portfolio project (early starter milestone).** Simulated banking only. No real money, customer records, or payment network integrations.

## Implemented now
- Java 21 / Spring Boot 3.3.5 Maven multi-module foundation.
- Ledger service HTTP status endpoint and pure double-entry balance validator with unit tests.
- Local PostgreSQL, Redis, Kafka Docker Compose definitions (not yet connected to the service).
- GitHub Actions Maven verification workflow.

**Not implemented yet:** persistence, transfers, authentication, Kafka producers/consumers, microservice communication, Kubernetes, monitoring, and full security. Do not use for actual banking.

## Requirements
Java 21, Maven 3.9+, Docker with Compose plugin (optional).

## Run
```bash
mvn clean verify
mvn -pl services/ledger-service spring-boot:run
curl http://localhost:8081/api/v1/ledger/status
```

Optional infrastructure:
```bash
docker compose up -d
```
The Compose stack is for local experimentation. Default passwords and ports are **development-only**.

## Design
See [docs/architecture.md](docs/architecture.md) for the target architecture and financial invariants.

## Next milestone
Implement immutable PostgreSQL journal posting with Flyway, transactional constraints, and Testcontainers concurrency tests. Only after that, build account and payment APIs.
