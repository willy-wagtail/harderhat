# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Use Spring Boot version 4.0.0 or above. There has been changes to Spring's module structure. Fetch their docs to confirm
imports.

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

This is a **Spring Boot 4.0.1** application using **Java 25** and **Spring Modulith** for modular architecture. The
project is a construction site safety observation system.

### Module Structure

The codebase uses Spring Modulith with domain-driven modules:

- **observations** - Core domain: observation lifecycle management with sealed types
- **sites** - Site/location management with DDD aggregate root pattern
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

- `Observation` - Sealed interface with states: DraftObservation, PendingTriageObservation, ActionCreatedObservation,
  ClosedObservation, ResolvedObservation, CancelledObservation
- `ObservationSubmissionResult` - Sealed interface for submission outcomes: PendingTriageObservation,
  ResolvedObservation
- `ObservationType` - Sealed interface: PositiveObservationType, NegativeObservationType
- `RiskAssessment` - Severity × Likelihood scoring

Infrastructure in `observations/infrastructure/`:

- `ObservationController` - REST endpoints
- `ObservationDataAdapter` - Infrastructure wrapper with Nullables pattern (see Testing section)
- `ObservationRepository` - Spring Data JPA interface (used by adapter)
- `ObservationEntity` - JPA entity (Lombok `@Builder`) with `ObservationMapper` for domain conversion

### Domain Model: Sites (DDD Aggregate Root)

The sites module demonstrates the **DDD aggregate root pattern**:

- `Site` is the aggregate root; `SiteLocation` is a child entity managed only through Site
- Domain records have business methods that return new instances (immutability):
  ```java
  public record Site(UUID id, String name, List<SiteLocation> locations, UUID primaryContractorId) {
      public Site createNewLocation(String locationName) { ... }
      public Site removeLocation(UUID locationId) { ... }
  }
  ```
- No separate `SiteLocationRepository` - locations are persisted via cascade through `SiteRepository`
- JPA: `@OneToMany(cascade = ALL, orphanRemoval = true)` on SiteEntity.locations

### REST API

#### Observations (`/observations`)

- `GET /observations` - List observations
- `POST /observations/creation` - Create draft
- `GET /observations/{id}` - Get observation
- `POST /observations/{id}/submission` - Submit for triage (returns PendingTriageObservation or ResolvedObservation)
- `POST /observations/{id}/actions/creation` - Create action
- `POST /observations/{id}/cancellation` - Cancel observation

#### Sites (`/sites`)

- `GET /sites` - List sites
- `POST /sites/creation` - Create site (optionally with initial locations)
- `GET /sites/{siteId}` - Get site
- `GET /sites/{siteId}/locations` - List locations for site
- `POST /sites/{siteId}/locations/creation` - Add location to site
- `DELETE /sites/{siteId}/locations/{locationId}` - Remove location from site

### API Documentation

- **Swagger UI**: http://localhost:8080/swagger
- **OpenAPI JSON**: http://localhost:8080/api-docs

### Database

**Spring Data JPA** with **Liquibase** migrations (`src/main/resources/db/changelog/`).

Profiles:

- **local** (default): H2 in-memory (`jdbc:h2:mem:harderhat`), H2 Console at `/h2`
- **local-docker**: PostgreSQL 18 + Grafana LGTM stack via Docker Compose

The `local-docker` profile uses `compose.yaml` with Spring Boot's Docker Compose support - datasource and OTLP endpoints
are auto-configured.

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

Infrastructure wrappers use
the [Nullables pattern](https://www.jamesshore.com/v2/projects/nullables/testing-without-mocks) by James Shore for
sociable testing without mocks.

`ObservationDataAdapter` wraps database access with factory methods:

- `create(jpaRepository)` - Production: delegates to Spring Data JPA
- `createNull()` - Testing: in-memory storage (stubbed)
- `createNull(initialData)` - Testing: pre-populated in-memory storage

Structure (all in one file):

```java
class ObservationDataAdapter {
  static ObservationDataAdapter create(ObservationRepository jpa) { ...}

  static ObservationDataAdapter createNull() { ...}

  // Business methods: findAll(), findById(), save(), clear()

  private interface DataSource { ...
  }

  private record RealDataSource(ObservationRepository jpa) implements DataSource { ...
  }

  private record StubbedDataSource(Map<UUID, ObservationEntity> data) implements DataSource { ...
  }
}
```

### MockMvcTester with AssertJ

Use `MockMvcTester` (Spring's AssertJ-style tester) with `@WebMvcTest` and a `@TestConfiguration` to wire the service
with a nulled adapter. Inject the adapter and use `@BeforeEach` to clear data between tests:

```java

@WebMvcTest(SiteController.class)
class SiteControllerTest {
  @Autowired
  MockMvcTester mockMvcTester;
  @Autowired
  JsonMapper jsonMapper;  // Jackson 3 (tools.jackson.databind.json.JsonMapper)
  @Autowired
  SiteDataAdapter siteDataAdapter;

  @BeforeEach
  void setUp() {
    siteDataAdapter.clear();  // Prevent test pollution
  }

  @Test
  void create_returnsSite() {
    var requestBody = """
        {"name": "Main Site", "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000"}
        """;

    mockMvcTester.post().uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Site.class)
        .satisfies(site -> {
          assertThat(site.id()).isNotNull();
          assertThat(site.name()).isEqualTo("Main Site");
        });
  }

  @TestConfiguration
  static class Config {
    @Bean
    SiteDataAdapter siteDataAdapter() {
      return SiteDataAdapter.createNull();
    }

    @Bean
    SiteService siteService(SiteDataAdapter siteDataAdapter) {
      return new SiteService(siteDataAdapter, new SiteMapper(new SiteLocationMapper()));
    }
  }
}
```

Key patterns:

- `mockMvcTester.get().uri(...).assertThat()` / `mockMvcTester.post().uri(...).assertThat()` for requests
- `.hasStatusOk().bodyJson().convertTo(Class)` for AssertJ-style assertions
- `.exchange()` + `getResponse().getContentAsString()` to extract data for subsequent requests
- `JsonMapper` (Jackson 3) for serialization - auto-configured by Spring Boot 4
- `@BeforeEach` with `adapter.clear()` to prevent test pollution between tests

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
