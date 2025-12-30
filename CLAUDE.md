# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
./mvnw clean install          # Full build
./mvnw spring-boot:run        # Run application
./mvnw test                   # Run all tests (includes module verification)
./mvnw test -Dtest=ModulithTests  # Run module tests and generate documentation
```

## Architecture

This is a **Spring Boot 4.0.1** application using **Java 25** and **Spring Modulith** for modular architecture. The project is a construction site safety observation system.

### Module Structure

The codebase uses Spring Modulith with domain-driven modules:

- **observations** - Core domain: observation lifecycle management with sealed types
- **sites** - Site/location management (stub)
- **actions** - Action tracking (stub)

Each module has:
- Public API in the parent package (e.g., `observations/`)
- Internal implementation in `internal/` subpackage
- `package-info.java` with `@NullMarked` annotation

### Domain Model: Observations

The observation lifecycle uses a **sealed record pattern** with state machine:

```
DRAFT → PENDING_TRIAGE → ACTION_CREATED → CLOSED
  ↓           ↓
CANCELLED  CANCELLED
```

Key sealed types in `observations/internal/`:
- `Observation` - Sealed interface with states: Draft, PendingTriage, ActionCreated, Closed, Cancelled
- `ObservationType` - Sealed interface: PositiveObservationType, NegativeObservationType
- `RiskAssessment` - Severity × Likelihood scoring (1-25 range)
- `Request` - Sealed interface: SubmissionRequest, ActionCreationRequest

### REST API

Base path: `/observations`

Endpoints:
- `GET /observations` - List observations
- `POST /observations/creation` - Create draft
- `GET /observations/{id}` - Get observation
- `POST /observations/{id}/draft-submission` - Submit for triage
- `POST /observations/{id}/action-creation` - Create action
- `POST /observations/{id}/closure` - Close observation
- `POST /observations/{id}/cancellation` - Cancel observation

### API Documentation

- **Swagger UI**: http://localhost:8080/swagger
- **OpenAPI JSON**: http://localhost:8080/api-docs

### Actuator Endpoints

All endpoints exposed at http://localhost:8080/actuator (configured via `management.endpoints.web.exposure.include: "*"`)

Key endpoints: `/actuator/health`, `/actuator/info`, `/actuator/modulith`, `/actuator/liquibase`, `/actuator/mappings`

### Database

- **H2 in-memory** database (`jdbc:h2:mem:harderhat`)
- **Liquibase** migrations in `src/main/resources/db/changelog/`
- H2 Console available at `/h2-console`
- Schema not yet implemented (placeholder migration only)

## Code Patterns

- **Null safety**: All packages use `@NullMarked` from JSpecify; nullable fields use `@Nullable`
- **Immutability**: Domain models are records
- **Sealed types**: Restrict inheritance for type safety
- **JSON**: Use `@JsonProperty` annotations for field mapping

## Key Dependencies

- Spring Modulith 2.0.1 (module verification, documentation generation, observability)
- SpringDoc OpenAPI 3.0.0 (Swagger UI and OpenAPI spec generation)
- Liquibase (database migrations)
- Lombok (annotation processing)
- JSpecify (null safety annotations)
