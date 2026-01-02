# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

Use `mvn` or `./mvnw` (Maven wrapper - no Maven installation required).

```bash
mvn clean install                     # Full build
mvn spring-boot:run                   # Run with default profile (local, H2 database)
mvn spring-boot:run -Dspring-boot.run.profiles=local-docker  # Run with PostgreSQL via Docker Compose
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
- Public API in the parent package (e.g., `observations/ObservationService.java`)
- Domain types in `models/` subpackage (sealed interfaces, records, value objects)
- Request DTOs in `models/requests/` subpackage
- Exceptions in `models/exceptions/` subpackage
- Infrastructure in `infrastructure/` subpackage (Controller, Repository, Entity, Mapper, DataAdapter)
- `package-info.java` with `@NullMarked` annotation

### Domain Model: Observations

The observation lifecycle uses a **sealed record pattern** with state machine:

```
DRAFT → PENDING_TRIAGE → ACTION_CREATED → CLOSED
  ↓           ↓                ↓
CANCELLED  CANCELLED      CANCELLED

DRAFT → ALREADY_RESOLVED (when resolved=true at submission, skips triage)
```

Key sealed types in `observations/models/` (public API):
- `Observation` - Sealed interface with states: DraftObservation, PendingTriageObservation, ActionCreatedObservation, ClosedObservation, ResolvedObservation, CancelledObservation
- `ObservationSubmissionResult` - Sealed interface for submission outcomes: PendingTriageObservation, ResolvedObservation
- `ObservationType` - Sealed interface: PositiveObservationType, NegativeObservationType
- `RiskAssessment` - Severity × Likelihood scoring

Infrastructure in `observations/infrastructure/`:
- `ObservationController` - REST endpoints
- `ObservationDataAdapter` - Infrastructure wrapper with Nullables pattern (see Testing section)
- `ObservationRepository` - Spring Data JPA interface (used by adapter)
- `ObservationEntity` - JPA entity (Lombok `@Builder`) with `ObservationMapper` for domain conversion

### REST API

Base path: `/observations`

Endpoints:
- `GET /observations` - List observations
- `POST /observations/creation` - Create draft
- `GET /observations/{id}` - Get observation
- `POST /observations/{id}/submission` - Submit for triage (returns PendingTriageObservation or ResolvedObservation)
- `POST /observations/{id}/actions/creation` - Create action
- `POST /observations/{id}/cancellation` - Cancel observation

### API Documentation

- **Swagger UI**: http://localhost:8080/swagger
- **OpenAPI JSON**: http://localhost:8080/api-docs

### Database

**Spring Data JPA** with **Liquibase** migrations (`src/main/resources/db/changelog/`).

Profiles:
- **local** (default): H2 in-memory (`jdbc:h2:mem:harderhat`), H2 Console at `/h2`
- **local-docker**: PostgreSQL 18 + Grafana LGTM stack via Docker Compose

The `local-docker` profile uses `compose.yaml` with Spring Boot's Docker Compose support - datasource and OTLP endpoints are auto-configured.

### Observability (local-docker profile)

The `local-docker` profile includes a Grafana LGTM (Loki, Grafana, Tempo, Mimir) stack for metrics, traces, and logs:

- **Grafana UI**: http://localhost:3000 (admin/admin)
- **OTLP HTTP**: port 4318 (metrics, traces, logs)
- **OTLP gRPC**: port 4317

Spring Boot auto-configures OpenTelemetry to export to the LGTM stack. Tracing sampling is set to 100% for development.

## Code Patterns

- **Null safety**: All packages use `@NullMarked` from JSpecify; nullable fields use `@Nullable`
- **Immutability**: Domain models are records
- **Sealed types**: Restrict inheritance for type safety
- **JSON**: Use `@JsonProperty` annotations for field mapping
- **Exceptions**: Domain exceptions extend `RuntimeException` with `@ResponseStatus` for HTTP mapping:
  ```java
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public class ObservationNotFoundException extends RuntimeException { ... }
  ```

## Testing

### Nullables Pattern

Infrastructure wrappers use the [Nullables pattern](https://www.jamesshore.com/v2/projects/nullables/testing-without-mocks) by James Shore for sociable testing without mocks.

`ObservationDataAdapter` wraps database access with factory methods:
- `create(jpaRepository)` - Production: delegates to Spring Data JPA
- `createNull()` - Testing: in-memory storage (stubbed)
- `createNull(initialData)` - Testing: pre-populated in-memory storage

Structure (all in one file):
```java
class ObservationDataAdapter {
    static ObservationDataAdapter create(ObservationRepository jpa) { ... }
    static ObservationDataAdapter createNull() { ... }

    // Business methods: findAll(), findById(), save()

    private interface DataSource { ... }
    private record RealDataSource(ObservationRepository jpa) implements DataSource { ... }
    private record StubbedDataSource(Map<UUID, ObservationEntity> data) implements DataSource { ... }
}
```

### MockMvcTester with AssertJ

Use `MockMvcTester` (Spring's AssertJ-style tester) with `@WebMvcTest` and a `@TestConfiguration` to wire the service with a nulled adapter:

```java
@WebMvcTest(ObservationController.class)
class ObservationControllerTest {
    @Autowired
    MockMvcTester mockMvcTester;

    @Autowired
    JsonMapper jsonMapper;  // Jackson 3 (tools.jackson.databind.json.JsonMapper)

    @Test
    void createDraft_returnsDraftObservation() {
        var requestBody = """
            {"siteId": "550e8400-e29b-41d4-a716-446655440000"}
            """;

        assertThat(mockMvcTester.post().uri("/observations/creation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .hasStatusOk()
            .bodyJson()
            .convertTo(DraftObservation.class)
            .satisfies(draft -> {
                assertThat(draft.id()).isNotNull();
                assertThat(draft.status()).hasToString("DRAFT");
            });
    }

    @TestConfiguration
    static class Config {
        @Bean
        ObservationService observationService() {
            return new ObservationService(
                ObservationDataAdapter.createNull(),
                new ObservationMapper()
            );
        }
    }
}
```

Key patterns:
- `mockMvcTester.get().uri(...)` / `mockMvcTester.post().uri(...)` for requests
- `assertThat(request).hasStatusOk().bodyJson()...` for AssertJ-style assertions
- `.convertTo(Class)` to deserialize response body
- `.exchange()` + `getResponse().getContentAsString()` to extract data for subsequent requests
- `JsonMapper` (Jackson 3) for serialization - auto-configured by Spring Boot 4

This tests Controller + Service together with in-memory storage, avoiding mocks while keeping tests fast.

## Key Dependencies

- Spring Modulith 2.0.1 (module verification, documentation generation, observability)
- Spring Data JPA (database access)
- Jackson 3 (`tools.jackson.databind.json.JsonMapper` replaces ObjectMapper)
- SpringDoc OpenAPI 3.0.0 (Swagger UI and OpenAPI spec generation)
- Liquibase (database migrations)
- Lombok (annotation processing, `@Builder` for entities)
- JSpecify (null safety annotations)

## CI/CD

GitHub Actions workflow in `.github/workflows/ci.yml`:
- Triggers on push to `main` and pull requests
- Runs `mvn clean verify` (build + tests)
- Uploads JAR artifact on successful main branch builds
- Artifacts available in Actions tab for 30 days
