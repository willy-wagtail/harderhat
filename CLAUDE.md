# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
mvn clean install                     # Full build
mvn spring-boot:run                   # Run application
mvn test                              # Run all tests (includes module verification)
mvn test -Dtest=ModulithTests         # Run module tests and generate documentation
mvn test -Dtest=ClassName             # Run single test class
mvn test -Dtest=ClassName#methodName  # Run single test method
```

## Architecture

This is a **Spring Boot 4.0.1** application using **Java 25** and **Spring Modulith** for modular architecture. The project is a construction site safety observation system.

### Module Structure

The codebase uses Spring Modulith with domain-driven modules:

- **observations** - Core domain: observation lifecycle management with sealed types
- **sites** - Site/location management (stub)
- **actions** - Action tracking (stub)

Each module has:
- Public domain types in the parent package (e.g., `observations/`)
- Internal implementation in `internal/` subpackage (Controller, Service, Repository, Entity, Mapper)
- `package-info.java` with `@NullMarked` annotation

### Domain Model: Observations

The observation lifecycle uses a **sealed record pattern** with state machine:

```
DRAFT → PENDING_TRIAGE → ACTION_CREATED → CLOSED
  ↓           ↓
CANCELLED  CANCELLED
```

Key sealed types in `observations/` (public API):
- `Observation` - Sealed interface with states: DraftObservation, PendingTriageObservation, ActionCreatedObservation, ClosedObservation, CancelledObservation
- `ObservationType` - Sealed interface: PositiveObservationType, NegativeObservationType
- `RiskAssessment` - Severity × Likelihood scoring (1-25 range)

Internal implementation in `observations/internal/`:
- `ObservationController` - REST endpoints
- `ObservationService` - Business logic
- `ObservationRepository` - Spring Data JPA repository
- `ObservationEntity` - JPA entity (Lombok `@Builder`) with `ObservationMapper` for domain conversion

### REST API

Base path: `/observations`

Endpoints:
- `GET /observations` - List observations
- `POST /observations/draft-creation` - Create draft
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
- **Spring Data JPA** for persistence
- **Liquibase** migrations in `src/main/resources/db/changelog/`
- H2 Console available at `/h2`
- Tables: `observations`, `observation_evidence` (junction table for uploaded evidence)

### Profiles

- **default** - H2 in-memory, all actuator endpoints exposed
- **dev** - Development configuration
- **prod** - Production locked-down configuration

## Code Patterns

- **Null safety**: All packages use `@NullMarked` from JSpecify; nullable fields use `@Nullable`
- **Immutability**: Domain models are records
- **Sealed types**: Restrict inheritance for type safety
- **JSON**: Use `@JsonProperty` annotations for field mapping

## Key Dependencies

- Spring Modulith 2.0.1 (module verification, documentation generation, observability)
- Spring Data JPA (database access)
- SpringDoc OpenAPI 3.0.0 (Swagger UI and OpenAPI spec generation)
- Liquibase (database migrations)
- Lombok (annotation processing, `@Builder` for entities)
- JSpecify (null safety annotations)
