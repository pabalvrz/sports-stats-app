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

## Run Locally

From this directory:

```bash
./mvnw spring-boot:run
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

From this directory:

```bash
./mvnw clean test
```

Architecture tests use ArchUnit with JUnit 5 to analyze production classes only.
They enforce domain independence from Spring, JPA, Hibernate and outer layers,
application independence from infrastructure, separation of input and output
adapters in both directions, and absence of cycles between architectural layers.

Run the architecture suite independently:

```bash
./mvnw -Dtest=ArchitectureTest test
```

Run all tests and the existing JaCoCo coverage checks:

```bash
./mvnw clean verify
```

On Windows, use `./mvnw.cmd` instead of `./mvnw`. Architecture violations fail
the Maven build. The existing GitHub Actions workflow runs `clean verify`, so it
also runs this suite without an additional CI step.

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

The domain layer should not depend on Spring, JPA, REST APIs or infrastructure details.

`Sport` is the domain model. It protects its own invariants, including required identifiers and valid sport names. Name validation and trimming are internal domain behavior; the domain model should not expose public normalization utility methods just so application or infrastructure code can call them.

### application

The application layer contains one use case per operation. The REST controller calls each use case directly. The use cases manage transactions, invoke the domain model and use `SportRepositoryPort` from the domain to access persistence. They report missing sports through `SportNotFoundException`.

Use cases cover creating, updating, activating, deactivating, listing, and looking up sports by id or name. The listing use case passes the optional `active` filter to the repository when supplied.

- `Sport` is the domain model.
- `SportResult` is the application output returned by use cases.
- `SportResponse` is the REST response returned by controllers.

For name lookup, `GetSportByNameUseCase` passes the input name to `SportRepositoryPort.findByName(...)`. The persistence adapter handles whitespace and case matching.

### infrastructure

Contains technical adapters and framework-specific implementations.

Responsibilities:

- REST controllers
- Request and response DTOs
- Persistence entities
- Spring Data repositories
- Persistence mappers
- JPA adapters
- Framework configuration when needed
