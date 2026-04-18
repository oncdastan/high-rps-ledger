# High RPS Ledger Simulation

## Project Goal

This project simulates a high-throughput ledger backend where money transfers between accounts must remain correct under heavy load. The goal is to provide a clean baseline for safe money movement, auditability of failures, and traceability of requests while evolving toward higher RPS and production-grade hardening.

## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Maven
- More will be added later, including the frontend.

## Repo layout

- `backend/` — Spring Boot API (Maven `pom.xml` lives here).
- `frontend/` — planned Vite + React dashboard; placeholder `README.md` until the app is scaffolded.

## Architecture

Java code under `backend/src/main/java/com/oncdastan/ledger/` follows a layered, hexagonal-style structure:

- `domain`: core business models and rules (`Account`, `Transaction`, `TransferMoneyService`) with no Spring annotations.
- `application`: use-case ports and orchestration services; owns transaction boundaries and idempotency checks.
- `infrastructure/persistence/postgresql`: JPA entities, repositories, and mappers that adapt domain models to PostgreSQL.
- `infrastructure/web`: REST API layer (`LedgerController`) for transfers and account reads.
- `config`: Spring bean wiring (`LedgerConfig`) that connects pure domain logic to Spring-managed application services.

## Local Database Configuration

This project uses Spring Boot property files for local database overrides.

### Files

- Base config: `backend/src/main/resources/application.properties`
- Local template (committed): `backend/src/main/resources/application-local.example.properties`
- Local real values (gitignored): `backend/src/main/resources/application-local.properties`

`application.properties` imports `application-local.properties` with:

`spring.config.import=optional:classpath:application-local.properties`

### First-time setup

1. Copy `backend/src/main/resources/application-local.example.properties` to `backend/src/main/resources/application-local.properties`.
2. Fill in your real local PostgreSQL values.
3. Run the app:

- From repository root:

```bash
mvn -f backend/pom.xml spring-boot:run
```

OR

- From `backend/` folder:

```bash
cd backend
mvn spring-boot:run
```

### Notes

- Do not commit `backend/src/main/resources/application-local.properties` (it is in `.gitignore`).
- Use `backend/src/main/resources/application-local.example.properties` as the shareable template.
