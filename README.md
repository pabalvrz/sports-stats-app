# sports-stats-app

Open source microservices-based sports statistics platform built with Java, Spring Boot, PostgreSQL and Docker.

## Project Status

This project is in its early development phase.

The current focus is the first backend microservice: `sports-catalog-service`, which exposes the initial sports catalog API and establishes the project architecture for future services.

## Architecture Approach

This repository is organized as a monorepo.

Each backend service lives inside the `services/` directory as an independent Spring Boot application.

```txt
sports-stats-app/
|-- services/
|   `-- sports-catalog-service/
|-- .github/
|-- README.md
|-- CONTRIBUTING.md
`-- LICENSE
```

## Current Services

### sports-catalog-service

Spring Boot microservice responsible for the shared sports catalog domain.

The first supported aggregate is `Sport`, with endpoints to create, list, filter by active status, retrieve by identifier, retrieve by name, update, activate, and deactivate sports.

Current status:

* Spring Boot project created
* Java 21 configured
* Maven configured
* PostgreSQL local dependency prepared
* Flyway migration for the `sports` table
* Actuator health check available
* Sports REST API available

Sports API summary:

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

See the service README for full API examples:

```txt
services/sports-catalog-service/README.md
```

## Planned Services

Future services may include:

* `football-service`
* `stats-service`
* Additional sport-specific services

## Tech Stack

* Java 21
* Spring Boot
* Maven
* PostgreSQL
* Flyway
* Docker
* Docker Compose
* JUnit
* Mockito
* Testcontainers

## Local Development

Install GNU Make on Windows or Linux, Java 21, and Docker with Compose. The
service uses its Maven Wrapper (`mvnw.cmd` on Windows, `./mvnw` on Linux).
From the repository root, `make` or `make help` lists commands and `make services`
lists services discovered automatically from `services/*/Makefile`.

`make clean`, `compile`, `build`, `test`, `test-architecture`, `verify`,
`docker-up`, `docker-down` and `docker-ps` operate on all discovered services.
For one service, add `SERVICE=sports-catalog-service`, for example:

```bash
make verify SERVICE=sports-catalog-service
make docker-up SERVICE=sports-catalog-service
make run SERVICE=sports-catalog-service
make docker-logs SERVICE=sports-catalog-service
```

`run` and `docker-logs` require an explicit service because they block.
`docker-down` stops containers without removing them or their data; start them
again with `docker-up`. Do not remove the PostgreSQL container if its data is
needed. Each service also supports `make help` directly in its own directory.

To add a microservice, put it under `services/<service-name>/` with a README and
a Makefile implementing the standard command contract in the architecture
skill. Discovery requires no change to the root Makefile.

Health check: `http://localhost:8080/actuator/health`.

## Contribution Flow

The project follows a branch-based workflow:

```txt
Issue -> Branch from develop -> Pull Request -> Review -> Merge into develop
```

Pull requests should target `develop`.

The `main` branch is reserved for stable releases.

## License

This project is licensed under the MIT License.

REST API contract tests use Karate and an isolated PostgreSQL Testcontainer.
With Docker running, use `make test-api SERVICE=sports-catalog-service` for
these tests or `make verify` for the complete verification and coverage gate.
See the [service README](services/sports-catalog-service/README.md) for reports
and guidance on adding scenarios.
