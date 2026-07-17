# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Run in dev mode (needs Postgres; see docker run command below or docker-compose)
./mvnw quarkus:dev

# Run all tests (uses in-memory H2 in PostgreSQL-compatibility mode, no real Postgres needed)
./mvnw test

# Run a single test class
./mvnw test -Dtest=InitiateCreditCardFacilityServiceTest

# Run a single test method
./mvnw test -Dtest=InitiateCreditCardFacilityServiceTest#methodName

# Package
./mvnw package

# Local Postgres for dev mode
docker run -d --name credit-card-db \
  -e POSTGRES_DB=credit_card_db \
  -e POSTGRES_USER=credit_card_user \
  -e POSTGRES_PASSWORD=credit_card_pass \
  -p 5432:5432 postgres:16-alpine

# Or full stack via docker-compose (Postgres + service)
docker-compose up --build
```

With the service running: OpenAPI at `/openapi`, Swagger UI at `/swagger-ui`, health check at `/health`. Dev-mode/docker-compose port is `8083` per `application.properties` (the README's example URLs use `8080`, which is stale).

## Architecture

Java 25 / Quarkus 3 microservice implementing the BIAN `initiate` action on the `credit-card-facility` Control Record, built with strict Hexagonal Architecture (Ports & Adapters):

```
com.bank.creditcard
├── domain
│   ├── model              -> CreditCardFacility (record), CreditCardFacilityStatus
│   ├── port.in             -> InitiateCreditCardFacilityUseCase (driving port + Command record)
│   └── port.out            -> CreditCardFacilityRepositoryPort (driven port)
├── application
│   └── service              -> InitiateCreditCardFacilityService (orchestrates the use case)
└── infrastructure
    ├── adapter.in.web        -> ExperienceCreditCardFacilityResource, BusinessCreditCardFacilityResource
    ├── adapter.out.persistence -> CreditCardFacilityEntity (Panache), CreditCardFacilityRepositoryAdapter
    ├── dto                    -> InitiateCreditCardFacilityRequest / Response (records)
    └── exception              -> ValidationExceptionMapper
```

Key rules to preserve when extending this codebase:

- **`domain` has zero framework dependencies** — no Quarkus, JPA, or JAX-RS imports. `CreditCardFacility` and its factory method `initiate(...)` express business semantics only (BIAN: initiating a facility generates its reference id and sets status `INITIATED`).
- **Two REST resources, one use case.** `ExperienceCreditCardFacilityResource` (web channel) and `BusinessCreditCardFacilityResource` share the same `InitiateCreditCardFacilityUseCase` port to avoid duplicating business logic — they only differ in URL prefix (`/web/experience/v1.0/...` vs `/business/v1.0/...`).
- **Adapters translate, they don't decide.** REST resources map HTTP DTOs to/from the domain via the use-case `Command`/domain record; `CreditCardFacilityRepositoryAdapter` is the only class aware of Panache/Postgres, implementing `CreditCardFacilityRepositoryPort`.
- New BIAN actions/Control Records should follow the same pattern: domain model + port.in use case + port.out repository port + application service + one adapter per inbound channel.

## Persistence

Each `credit-card-facility` creation is persisted to PostgreSQL, table `credit_card_facility`, managed via Flyway migrations in `src/main/resources/db/migration`. Add new migrations there following the `V<n>__description.sql` naming convention; `quarkus.hibernate-orm.database.generation=none` means schema changes must go through Flyway, not Hibernate auto-DDL.

Tests run against H2 in PostgreSQL-compatibility mode (`src/test/resources/application.properties`), with Flyway disabled and `drop-and-create` schema generation — so REST/integration tests (`@QuarkusTest` + RestAssured) never require a real Postgres instance.

## Environment variables

| Variable      | Description         | Default                                              |
|---------------|----------------------|-------------------------------------------------------|
| `DB_URL`      | Postgres JDBC URL    | `jdbc:postgresql://localhost:5432/credit_card_db`     |
| `DB_USERNAME` | DB username          | `credit_card_user`                                    |
| `DB_PASSWORD` | DB password          | `credit_card_pass`                                    |
