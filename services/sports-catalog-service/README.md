# sports-catalog-service

Microservice responsible for managing the sports catalog within the Open Sports Stats platform.

This service is part of the `sports-stats-app` monorepo. The repository root is not a Spring Boot application; this service is an independent Spring Boot application located under `services/sports-catalog-service`.

## Tech Stack

- Java 21
- Spring Boot
- Maven
- PostgreSQL
- Flyway
- Docker Compose
- Spring Boot Actuator
- JUnit 5
- ArchUnit
- JaCoCo
- GitHub Actions

## Development commands

Run `make help` in this directory to discover service commands, or use the root
Makefile with `SERVICE=sports-catalog-service`. GNU Make, Java 21 and Docker
Compose are required for the applicable commands on Windows and Linux. The
service Makefile selects the platform's Maven Wrapper. `make verify` runs
`clean verify`, including the coverage check. `make docker-up` starts PostgreSQL;
`make docker-down` stops its container without removing it or its data.

## Run Locally

From this directory:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Health check:

```http
GET /actuator/health
```

Expected response:

```json
{
  "status": "UP"
}
```

## Run Tests

The service includes automated tests to validate domain behavior, application use cases, infrastructure adapters and architectural boundaries.

Run all tests:

```bash
./mvnw clean test
```

On Windows:

```powershell
.\mvnw.cmd clean test
```

## Architecture Tests

Architecture tests use ArchUnit with JUnit 5 to automatically enforce the existing hexagonal architecture.

The architecture test suite analyzes production classes only, excluding test classes to avoid false positives caused by test-specific dependencies.

The architecture tests are located at:

```text
src/test/java/com/pabalvrz/sportsstatsapp/architecture/ArchitectureTest.java
```

### Enforced Architectural Rules

The following architectural rules are automatically verified.

| Rule | Description |
|------|-------------|
| `domainIsIndependentOfFrameworks` | Domain must not depend on Spring, JPA or Hibernate. |
| `domainIsIndependentOfOuterLayers` | Domain must not depend on application or infrastructure. |
| `applicationIsIndependentOfInfrastructure` | Application must not depend on infrastructure implementations. |
| `applicationIsIndependentOfTechnicalDetails` | Application must not depend on JPA, Hibernate, Spring Data, Spring Web or Spring HTTP. |
| `inputAdaptersAreIndependentOfOutputAdapters` | Input adapters must not depend directly on output adapters. |
| `outputAdaptersAreIndependentOfInputAdapters` | Output adapters must not depend directly on input adapters. |
| `controllersDoNotAccessOutputPorts` | REST controllers must not access domain output ports directly. |
| `jpaEntitiesResideInPersistence` | JPA entities must reside inside the infrastructure persistence entity package. |
| `restControllersResideInInputAdapters` | REST controllers must reside inside the infrastructure REST controller package. |
| `architecturalLayersAreFreeOfCycles` | Top-level architectural packages must not contain circular dependencies. |

### Domain Independence

The domain layer must remain independent of application, infrastructure and technical frameworks.

Business rules and invariants must remain inside domain models and must not depend on persistence or HTTP concerns.

### Application Independence

Application use cases orchestrate domain behavior and access external capabilities through domain output ports.

Application classes must remain independent of infrastructure implementations, persistence technologies and HTTP-specific classes.

Spring annotations such as `@Service` and `@Transactional` are allowed in the application layer.

### Adapter Isolation

Input and output adapters must remain independent of each other.

REST controllers must invoke application use cases instead of accessing domain output ports or persistence adapters directly.

JPA entities and REST controllers must remain inside their corresponding infrastructure packages.

### Circular Dependencies

Circular dependencies between top-level architectural packages are forbidden.

Dependencies within the same architectural layer are allowed.

### Run Architecture Tests

Architecture tests can be executed independently.

Linux:

```bash
./mvnw -Dtest=ArchitectureTest test
```

Windows:

```powershell
.\mvnw.cmd "-Dtest=ArchitectureTest" test
```

Architecture violations cause the test execution and Maven build to fail.

Architecture tests are also executed automatically during the standard Maven test lifecycle.

### Architecture Test Maintenance

When introducing new functionality:

- Existing architectural rules must continue passing.
- New domain models must remain independent of frameworks.
- New application use cases must respect existing dependency boundaries.
- New adapters must follow the existing package structure.
- Architectural rules must not be disabled to bypass implementation problems.
- New architecture rules should only be introduced when they protect meaningful architectural boundaries.

Architecture tests complement unit and integration tests. They do not replace functional testing or code reviews.

## Code Coverage

JaCoCo is used to measure code coverage and enforce the existing minimum coverage threshold.

Current minimum line coverage:

```text
90%
```

Run the complete Maven verification lifecycle:

```bash
./mvnw clean verify
```

On Windows:

```powershell
.\mvnw.cmd clean verify
```

This command:

- Compiles the application.
- Executes the existing test suite.
- Executes architecture tests.
- Packages the application.
- Generates the JaCoCo coverage report.
- Verifies the configured coverage threshold.

The build fails if any test fails or the configured coverage threshold is not met.

The JaCoCo report is available at:

```text
target/site/jacoco/index.html
```

## Continuous Integration

GitHub Actions automatically validates the service when applicable changes are introduced through pull requests targeting `develop` or pushes to `develop`.

The existing CI workflow is located at:

```text
.github/workflows/sports-catalog-service-ci.yml
```

The workflow executes:

```bash
./mvnw clean verify
```

The verification includes:

- Compilation.
- Existing automated tests.
- Architecture tests.
- JaCoCo coverage verification.

Architecture violations or insufficient code coverage cause the CI workflow to fail.

No additional CI step is required to execute architecture tests.

## Sports API

A `Sport` has an identifier, name, and active flag.

Sports are created active by default. Blank names are rejected by validation/domain rules and returned as `400 Bad Request`. Missing sports are returned as `404 Not Found`.

Available endpoints:

```http
POST /sports
GET /sports
GET /sports?active={true|false}
GET /sports/{id}
GET /sports/by-name/{name}
PUT /sports/{id}
PATCH /sports/{id}/activate
PATCH /sports/{id}/deactivate
```

### Create Sport

```http
POST /sports
Content-Type: application/json
```

Request:

```json
{
  "name": "Football"
}
```

Response:

```http
201 Created
Location: /sports/{id}
```

```json
{
  "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
  "name": "Football",
  "active": true
}
```

### List Sports

```http
GET /sports
```

Optional query parameter:

- `active=true` returns only active sports.
- `active=false` returns only inactive sports.
- Omitting `active` returns all sports.

The response is a JSON array with no guaranteed order. If no sports match, the response is `[]`.

Examples:

```http
GET /sports
GET /sports?active=true
GET /sports?active=false
```

Response:

```json
[
  {
    "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
    "name": "Football",
    "active": true
  },
  {
    "id": "b325ab0e-25ec-49c5-9987-a41e8d82a3ab",
    "name": "Tennis",
    "active": false
  }
]
```

### Get Sport By Id

```http
GET /sports/{id}
```

Response:

```json
{
  "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
  "name": "Football",
  "active": true
}
```

### Get Sport By Name

```http
GET /sports/by-name/{name}
```

Example:

```http
GET /sports/by-name/Football
```

Response:

```json
{
  "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
  "name": "Football",
  "active": true
}
```

### Update Sport

```http
PUT /sports/{id}
Content-Type: application/json
```

Request:

```json
{
  "name": "Association Football"
}
```

Response:

```json
{
  "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
  "name": "Association Football",
  "active": true
}
```

### Activate Sport

```http
PATCH /sports/{id}/activate
```

Response:

```json
{
  "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
  "name": "Football",
  "active": true
}
```

### Deactivate Sport

```http
PATCH /sports/{id}/deactivate
```

Response:

```json
{
  "id": "7d912d34-0a0d-4a21-a833-9b6f54f6d91d",
  "name": "Football",
  "active": false
}
```

## Error Responses

Invalid request body:

```http
400 Bad Request
```

```json
{
  "title": "Invalid request body",
  "detail": "name: name must not be blank"
}
```

Missing sport:

```http
404 Not Found
```

```json
{
  "title": "Sport not found",
  "detail": "Sport not found: Football"
}
```

## Architecture

The service follows a hexagonal architecture approach, separating domain, application and infrastructure concerns.

The architecture is based on the following principles:

- Domain-driven business modeling.
- Inward dependency direction.
- Explicit application use cases.
- Persistence access through domain output ports.
- Separation between input and output adapters.
- Framework-independent domain models.
- Functional vertical slices.

Current base package structure:

```text
com.pabalvrz.sportsstatsapp
|-- domain
|   |-- exception
|   |-- model
|   `-- ports
|       `-- out
|-- application
|   |-- exception
|   |-- result
|   `-- usecase
`-- infrastructure
    `-- adapters
        |-- input
        |   `-- rest
        |       |-- controller
        |       |-- exception
        |       |-- request
        |       `-- response
        `-- output
            `-- persistence
                |-- entity
                |-- mapper
                `-- repository
```

## Package Responsibilities

### domain

Contains the business model and pure domain concepts.

Responsibilities:

- Domain models
- Output ports
- Domain exceptions

The domain layer must not depend on Spring, JPA, Hibernate, application, infrastructure, REST APIs or persistence details.

`Sport` is the domain model. It protects its own invariants, including required identifiers and valid sport names. Name validation and trimming are internal domain behavior; the domain model should not expose public normalization utility methods just so application or infrastructure code can call them.

### application

The application layer contains one use case per operation. The REST controller calls each use case directly. The use cases manage transactions, invoke the domain model and use `SportRepositoryPort` from the domain to access persistence. They report missing sports through `SportNotFoundException`.

Use cases cover creating, updating, activating, deactivating, listing, and looking up sports by id or name. The listing use case passes the optional `active` filter to the repository when supplied.

- `Sport` is the domain model.
- `SportResult` is the application output returned by use cases.
- `SportResponse` is the REST response returned by controllers.

For name lookup, `GetSportByNameUseCase` passes the input name to `SportRepositoryPort.findByName(...)`. The persistence adapter handles whitespace and case matching.

The application layer may depend on domain but must not depend on infrastructure implementations or persistence and HTTP-specific technologies.

Spring service and transaction annotations are allowed.

### infrastructure

Contains technical adapters and framework-specific implementations.

Responsibilities:

- REST controllers
- REST exception handlers
- Request and response DTOs
- Persistence entities
- Spring Data repositories
- Persistence mappers
- JPA adapters
- Framework configuration when needed

Infrastructure may depend on application and domain.

Input adapters must not depend directly on output adapters, and output adapters must not depend directly on input adapters.

REST controllers must invoke application use cases rather than accessing domain output ports directly.

Persistence entities and REST controllers must remain inside their corresponding infrastructure packages.
### API tests

Karate exercises the REST contract over HTTP against a Spring Boot server on a
random port. Testcontainers starts an isolated PostgreSQL container and Flyway
runs the production migrations. Java 21, Maven Wrapper and a working Docker
engine are required; no local database or manually started server is needed.

Run `make test-api` in this directory (or `make test-api SERVICE=sports-catalog-service`
from the repository root). Run `make verify` for unit, architecture and API
checks and the JaCoCo coverage gate. Karate reports are in
`target/karate-reports/karate-summary.html`; CI uploads this directory even on
failure. JaCoCo's report is in `target/site/jacoco/index.html`.

See [the API scenario guide](src/test/resources/api/README.md) for the success and error cases covered by each feature. Add behavior scenarios under `src/test/resources/api/`. Use the shared create
feature for unique test data and assert the HTTP contract; do not rely on the
order of scenarios or on a fixed database state. The container is discarded
after each test run.

### Aggregate roots and domain events

The shared aggregate base lives in `domain.aggregate`, the event contract in `domain.event`, and Sport event records in `domain.event.sport`. `SportUpdatedEvent` carries both the previous name and the new normalized name.

`Sport` is an aggregate root. Its business fields remain immutable; effective transitions return a new instance and move pending events to it in order. Only persist and drain the latest instance. Reusing an earlier instance can create divergent histories, even though its events have been transferred, so it must be discarded. No-op transitions return the same instance and invalid operations leave its pending events intact. Reconstitution emits no events.

`pullDomainEvents()` returns an immutable list and clears the current instance. Events are immutable records containing their own identifiers, timestamps and business state at the time of the change. They are currently neither published nor durably stored; the persistence adapter reconstitutes a separate instance, so drain the transitioned aggregate itself before discarding it when event handling is introduced. Domain events and aggregate roots remain independent of infrastructure and serialization.
