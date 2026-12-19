# Sports Stats Architecture Skill

## Purpose

Use this skill when creating, modifying or reviewing code in the `sports-stats-app` repository.

This repository follows a microservices-based monorepo structure with Hexagonal Architecture and DDD principles.

The goal of this skill is to enforce a consistent architecture for future features, especially inside `sports-catalog-service`.

## Repository context

The repository root is not a Spring Boot application.

The root only acts as the monorepo container.

Expected root structure:

sports-stats-app/
├── services/
│   └── sports-catalog-service/
├── README.md
├── CONTRIBUTING.md
├── LICENSE
└── .github/

Current microservice:

services/sports-catalog-service

The microservice is an independent Spring Boot application inside the monorepo.

Current stack:

* Java 21
* Spring Boot
* Maven
* PostgreSQL
* Flyway
* Docker Compose Support
* Spring Boot Actuator
* GitHub Actions CI

## Base package

The base Java package is:

com.pabalvrz.sportsstatsapp

## Architectural style

The project uses:

* Hexagonal Architecture
* DDD-oriented domain modeling
* Functional vertical slices
* Clear separation between domain, application and infrastructure

Features must be implemented as complete functional slices, not as isolated technical tasks by layer.

Expected flow:

REST Controller
-> Application use case
-> Domain model
-> Output port
-> JPA adapter
-> Spring Data repository
-> PostgreSQL

## Required package structure

Inside the base package, use three main areas:

domain
application
infrastructure

Expected structure:

domain
|-- aggregate
|-- event
|   -- sport
|-- exception
|-- model
`-- ports
    `-- out

application
|-- exception
|-- result
`-- usecase

infrastructure
└── adapters
├── input
│   └── rest
│       ├── controller
│       ├── exception
│       ├── request
│       └── response
└── output
└── persistence
├── entity
├── mapper
└── repository

Concrete JPA adapters implement output ports and may live under the existing persistence package structure used by the service.

## Domain layer rules

The domain layer contains the business core.

It may contain:

* Domain models
* Domain exceptions
* Output ports

The domain layer must not depend on:

* Spring
* JPA
* Hibernate
* REST controllers
* Request DTOs
* Response DTOs
* Spring Data repositories
* Database entities

Domain models must:

* Protect their invariants.
* Be framework-free.
* Avoid persistence annotations.
* Avoid HTTP concerns.
* Use controlled creation.
* Separate new object creation from persistence reconstruction.
* Prefer explicit domain exceptions when an invariant is violated.
* Keep invariant validation inside the domain model.
* Avoid public static utility methods that expose internal normalization rules just so application or infrastructure can call them.

Recommended domain model pattern:

* Private constructor.
* Static factory method `create(...)` for new domain objects.
* Static factory method `reconstitute(...)` for rebuilding objects from persistence.
* Internal validation of required fields.
* Domain-specific exceptions where useful.

Example pattern:

public static Sport create(String name)

public static Sport reconstitute(UUID id, String name, boolean active)

A domain model should not be just a passive database mirror. It should represent a business concept and protect its basic consistency.

For `Sport`, name validation and trimming belong inside the model. Application use cases must not manually normalize sport names. If a lookup needs flexible matching, keep those matching details behind `SportRepositoryPort` and its persistence adapter.

## Domain exceptions

Domain exceptions live in:

domain/exception

Use them for domain invariant violations.

Examples:

* SportNameRequiredException
* SportIdentifierRequiredException

Domain exceptions should be specific and meaningful.

Prefer:

SportNameRequiredException

over:

IllegalArgumentException

for important domain rules.

## Output ports

Output ports live in:

domain/ports/out

They represent dependencies needed by the domain/application to communicate with external systems.

Example:

SportRepositoryPort

Output ports must work with domain models, not JPA entities.

Example:

public interface SportRepositoryPort {

```
Sport save(Sport sport);

Optional<Sport> findById(UUID id);

Optional<Sport> findByName(String name);

List<Sport> findAll();
```

}

Repository ports accept application input as needed, but matching and persistence details belong behind the port. For example, `findByName(...)` should accept the raw requested name; whitespace/case matching is handled by the persistence adapter, with the use case passing the raw input.

Do not duplicate the same contract with different names.

If `SportRepositoryPort` exists, do not also create another equivalent `SportRepository` interface.

## Application layer rules

The application layer contains concrete use cases in `application/usecase`, application result DTOs in `application/result` and application exceptions in `application/exception`.

Each use case exposes an `execute(...)` method that receives simple input values and returns application results. Controllers invoke use cases directly.

Current use cases are:

* CreateSportUseCase
* UpdateSportUseCase
* ActivateSportUseCase
* DeactivateSportUseCase
* GetSportByIdUseCase
* GetSportByNameUseCase
* ListSportsUseCase

Use cases orchestrate domain behavior and access persistence through output ports in `domain/ports/out`. Keep HTTP details, REST DTOs, JPA entities, Spring Data repositories and persistence mapping in infrastructure.

Using `@Service` and `@Transactional` in application is allowed. Read operations use `@Transactional(readOnly = true)`.

Example:

```java
@Service
public class CreateSportUseCase {
    private final SportRepositoryPort sportRepository;

    public CreateSportUseCase(SportRepositoryPort sportRepository) {
        this.sportRepository = sportRepository;
    }

    @Transactional
    public SportResult execute(String name) {
        Sport sport = sportRepository.save(Sport.create(name));
        return SportResult.from(sport);
    }
}
```

## Infrastructure layer rules

The infrastructure layer contains technical adapters.

It contains:

* REST input adapters.
* Persistence output adapters.
* JPA entities.
* Persistence mappers.
* Spring Data repositories.
* REST request DTOs.
* REST response DTOs.
* REST exception handlers.

Infrastructure can depend on application and domain.

Domain and application must not depend on infrastructure.

## REST input adapter rules

REST input adapters live in:

infrastructure/adapters/input/rest

Expected subpackages:

controller
exception
request
response

Controllers live in:

infrastructure/adapters/input/rest/controller

Request DTOs live in:

infrastructure/adapters/input/rest/request

Response DTOs live in:

infrastructure/adapters/input/rest/response

REST exception handlers live in:

infrastructure/adapters/input/rest/exception

Controllers must:

* Invoke concrete application use cases directly.
* Not depend on output ports.
* Not depend on Spring Data repositories.
* Not depend on JPA entities.
* Receive request DTOs.
* Return response DTOs.
* Map application result DTOs to response DTOs.
* Use Jakarta Validation in request DTOs where appropriate.
* Keep logic thin.

Controllers must not:

* Contain business logic.
* Contain persistence logic.
* Return JPA entities.
* Use JPA repositories.
* Build domain objects manually when the use case performs that operation.

For POST endpoints that create resources, prefer returning:

* HTTP 201 Created
* Location header
* Response body with the created resource

Example:

URI location = ServletUriComponentsBuilder.fromCurrentRequest()
.path("/{id}")
.buildAndExpand(sport.getId())
.toUri();

return ResponseEntity.created(location)
.body(SportResponse.from(sport));

For GET endpoints, returning the response DTO directly is acceptable. Spring will return 200 OK automatically.

## REST request DTO rules

Request DTOs live in:

infrastructure/adapters/input/rest/request

They represent HTTP input.

They may use Jakarta Validation annotations.

Example:

public record CreateSportRequest(
@NotBlank(message = "name must not be blank") String name
) {
}

Request DTOs must not be passed into application use cases.

Controllers must extract values from request DTOs and invoke application use cases directly.

## REST response DTO rules

Response DTOs live in:

infrastructure/adapters/input/rest/response

They represent HTTP output.

They can expose static factory methods from application result DTOs.

Example:

public record SportResponse(UUID id, String name, boolean active) {

```
public static SportResponse from(SportResult sport) {
    return new SportResponse(
            sport.id(),
            sport.name(),
            sport.active()
    );
}
```

}

Do not return domain models directly from controllers. Controllers should receive application result DTOs and map them to REST response DTOs.

Do not return JPA entities from controllers.

## REST exception handling rules

REST exception handlers live in:

infrastructure/adapters/input/rest/exception

Use `@RestControllerAdvice`.

Use `ProblemDetail` for API error responses.

Recommended mappings:

* Not found application exceptions → 404 Not Found
* Domain invariant exceptions → 400 Bad Request
* Request validation exceptions → 400 Bad Request

Example exceptions:

* SportNotFoundException → 404
* SportNameRequiredException → 400
* SportIdentifierRequiredException → 400
* MethodArgumentNotValidException → 400

Keep exception handling outside controllers.

## Persistence output adapter rules

Persistence output adapters live in:

infrastructure/adapters/output/persistence

Expected structure:

persistence
├── SportJpaAdapter.java
├── entity
│   └── SportJpaEntity.java
├── mapper
│   └── SportPersistenceMapper.java
└── repository
└── SpringDataSportJpaRepository.java

## JPA entity rules

JPA entities live in:

infrastructure/adapters/output/persistence/entity

JPA entities must:

* Stay only in infrastructure.
* Use JPA annotations.
* Not contain domain logic.
* Not be returned from application.
* Not be returned from controllers.
* Not be used in domain.
* Not be used in application use cases.
* Not be used in output ports.

Avoid `@Data` on JPA entities.

Prefer:

* `@Getter`
* `@Setter`
* `@NoArgsConstructor(access = AccessLevel.PROTECTED)`

The protected empty constructor exists for JPA/Hibernate.

If a mapper needs to create an entity, add a public constructor with required fields.

Example:

@Entity
@Table(name = "sports")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SportJpaEntity {

```
@Id
@Column(nullable = false, updatable = false)
private UUID id;

@Column(nullable = false, unique = true, length = 120)
private String name;

@Column(nullable = false)
private boolean active;

public SportJpaEntity(UUID id, String name, boolean active) {
    this.id = id;
    this.name = name;
    this.active = active;
}
```

}

## Persistence mapper rules

Persistence mappers live in:

infrastructure/adapters/output/persistence/mapper

They convert between domain models and JPA entities.

They must not contain business logic.

They must not call repositories.

They must not validate business rules beyond simple mapping.

When mapping from JPA entity to domain, use `reconstitute(...)`.

Example:

public final class SportPersistenceMapper {

```
private SportPersistenceMapper() {
}

public static SportJpaEntity toEntity(Sport sport) {
    return new SportJpaEntity(
            sport.getId(),
            sport.getName(),
            sport.isActive()
    );
}

public static Sport toDomain(SportJpaEntity entity) {
    return Sport.reconstitute(
            entity.getId(),
            entity.getName(),
            entity.isActive()
    );
}
```

}

## Spring Data repository rules

Spring Data repositories live in:

infrastructure/adapters/output/persistence/repository

They must extend Spring Data interfaces such as `JpaRepository`.

They must work with JPA entities.

They must not work with domain models.

They must not implement domain ports directly.

Example:

public interface SpringDataSportJpaRepository
extends JpaRepository<SportJpaEntity, UUID> {
}

## JPA adapter rules

JPA adapters live in the existing persistence adapter package:

infrastructure/adapters/output/persistence/repository

They implement output ports from:

domain/ports/out

They use:

* Spring Data repositories.
* Persistence mappers.
* JPA entities internally.

They return domain models to application.

They must not expose JPA entities outside infrastructure.

Example:

@Repository
public class SportJpaAdapter implements SportRepositoryPort {

```
private final SpringDataSportJpaRepository springDataRepository;

public SportJpaAdapter(SpringDataSportJpaRepository springDataRepository) {
    this.springDataRepository = springDataRepository;
}

@Override
public Sport save(Sport sport) {
    SportJpaEntity entity = SportPersistenceMapper.toEntity(sport);
    SportJpaEntity savedEntity = springDataRepository.save(entity);
    return SportPersistenceMapper.toDomain(savedEntity);
}

@Override
public Optional<Sport> findById(UUID id) {
    return springDataRepository.findById(id)
            .map(SportPersistenceMapper::toDomain);
}

@Override
public List<Sport> findAll() {
    return springDataRepository.findAll()
            .stream()
            .map(SportPersistenceMapper::toDomain)
            .toList();
}
```

}

## Flyway rules

Database schema changes must be done through Flyway migrations.

Migrations live in:

src/main/resources/db/migration

Important database constraints must be represented in SQL.

If a field is functionally unique, add a UNIQUE constraint.

JPA annotations and Flyway SQL must be coherent.

Example for sports:

CREATE TABLE sports (
id UUID PRIMARY KEY,
name VARCHAR(120) NOT NULL UNIQUE,
active BOOLEAN NOT NULL
);

## Feature implementation order

When implementing a new feature, follow this order:

1. Domain model.
2. Domain exceptions.
3. Application use cases.
4. Output ports.
5. Application exceptions.
6. Persistence entity.
7. Persistence mapper.
8. Spring Data repository.
9. JPA adapter.
10. REST request DTOs.
11. REST response DTOs.
12. REST controller.
13. REST exception handler.
14. Flyway migration.
15. Tests.
16. Documentation if the feature introduces relevant decisions.

## Vertical slice rule

Prefer implementing a complete feature from API to database instead of creating isolated technical layers without functional value.

A feature should usually include:

* Domain concept.
* Application use case.
* Persistence.
* REST API.
* Error handling.
* Database migration.
* Tests.

## Testing expectations

Tests should respect the architecture.

Recommended test levels:

* Domain tests for business invariants.
* Application tests for use case behavior.
* Infrastructure tests for REST and persistence when needed.

Do not test implementation details unnecessarily.

Prefer testing behavior and architectural boundaries.

## Documentation expectations

Update documentation only when the feature introduces relevant architectural or functional decisions.

Do not update documentation just for trivial internal changes.

## Naming conventions

Use consistent names.

Examples:

Domain model:

Sport

Domain exceptions:

SportNameRequiredException
SportIdentifierRequiredException

Application use cases:

CreateSportUseCase
UpdateSportUseCase
ActivateSportUseCase
DeactivateSportUseCase
GetSportByIdUseCase
GetSportByNameUseCase
ListSportsUseCase

Output ports:

SportRepositoryPort

Application exceptions:

SportNotFoundException

REST controller:

SportController

REST request:

CreateSportRequest

REST response:

SportResponse

Persistence entity:

SportJpaEntity

Persistence mapper:

SportPersistenceMapper

Spring Data repository:

SpringDataSportJpaRepository

JPA adapter:

SportJpaAdapter

## Things to avoid

Do not put Spring annotations in domain.

Do not put JPA annotations in domain.

Do not put JPA entities in application.

Use domain output ports for persistence in application use cases.

Do not return JPA entities from REST controllers.

Do not pass REST request DTOs into use cases.

Do not return REST response DTOs from use cases.

Do not put business logic in controllers.

Do not put business logic in mappers.

Do not put business logic in JPA entities.

Do not duplicate ports with different names.

Do not create code-first database schema changes without Flyway migrations.

Do not over-engineer early, but keep the architecture clean.

## Review checklist

Before accepting a feature, verify:

* Domain has no Spring/JPA dependencies.
* Domain model protects basic invariants.
* Use cases are in `application/usecase`.
* Output ports are in `domain/ports/out`.
* Use cases depend on domain output ports.
* REST controller invokes concrete application use cases directly.
* REST request/response DTOs stay in infrastructure REST.
* JPA entities stay in infrastructure persistence.
* Spring Data repositories work only with JPA entities.
* JPA adapter implements the output port.
* Persistence mapper uses `reconstitute(...)` when rebuilding domain objects.
* Flyway migration exists for database changes.
* Constraints are consistent between DB and JPA.
* Tests pass with `./mvnw clean test`.
* New microservices have a documented Makefile implementing and validating the standard command contract.

## Microservice development command contract

Every new microservice lives in `services/<service-name>/` and includes a
Makefile and a README documenting local commands. The root Makefile discovers
service Makefiles automatically; do not register service names in it.

Each service Makefile must provide `help`, `clean`, `compile`, `build`, `test`,
`test-architecture`, `verify`, `run`, `docker-up`, `docker-down`, `docker-logs`
and `docker-ps`. Help must describe the public commands. Encapsulate the service's
technology-specific build, test and runtime commands, use its existing wrapper
when available, and support applicable local development environments. Preserve
non-zero exit codes and avoid destructive default operations. If an optional
capability is not applicable, explicitly report that fact; never silently skip
a failed or incomplete implementation.

### Microservice creation checklist

* Create the service Makefile and document its commands in the README.
* Validate its standard targets, failure propagation and automatic discovery.
* Review help, environment support and non-destructive defaults.

## REST API contract tests

For services exposing a REST API, add behavior-oriented Karate tests that send
real HTTP requests to a random-port application backed by an isolated
Testcontainers database with production Flyway migrations. Give each scenario
independent data and avoid ordering assumptions. Run API tests with Maven
Failsafe during verify and expose `test-api` in the service Makefile and root
delegation; the isolated target must perform required setup and cleanup. Keep
unit and architecture tests separate, preserve JaCoCo's coverage gate, and
publish Karate reports in CI even on failure. Document Docker requirements,
commands, reports and how to add scenarios. This does not apply to services
without a REST API.

## Aggregate roots and domain events

Place AggregateRoot in domain.aggregate, DomainEvent in domain.event and aggregate-specific event records in a subpackage such as domain.event.sport. Keep aggregate models such as Sport in domain.model. SportUpdatedEvent contains the previous name and the new normalized name alongside the event metadata and active state.

When domain events are required, use a Java-only aggregate root and immutable typed event records implementing DomainEvent. Emit events only after invariant validation and only for effective business transitions; reconstitution emits none. Include event ID, aggregate ID, occurrence time and the business state at the time of the change. Keep domain events independent of frameworks, transport and serialization.

For immutable aggregate transitions, move pending events in order to the successor without regenerating them. Only persist and drain the latest instance; discard earlier instances because reusing them creates divergent histories. A controlled pullDomainEvents operation returns an immutable copy and clears the current instance. Document and test lifecycle, no-ops, validation, defensive extraction and prior-instance reuse. The persistence adapter can reconstitute a distinct object, so retain the transitioned instance when future event handling is added. Do not add publication, outbox or shared libraries merely for this convention.
