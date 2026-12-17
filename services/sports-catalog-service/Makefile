.DEFAULT_GOAL := help
ifeq ($(OS),Windows_NT)
MVNW := mvnw.cmd
else
MVNW := ./mvnw
endif
.PHONY: help clean compile build test test-architecture verify run docker-up docker-down docker-logs docker-ps

help: ## Show sports-catalog-service commands.
	@echo sports-catalog-service commands:
	@echo   clean              Clean generated build files.
	@echo   compile            Compile the service.
	@echo   build              Package and run tests.
	@echo   test               Run all tests.
	@echo   test-architecture  Run architecture tests.
	@echo   verify             Clean and verify, including coverage.
	@echo   run                Start the application.
	@echo   docker-up          Start containers.
	@echo   docker-down        Stop containers and preserve their data.
	@echo   docker-logs        Follow container logs.
	@echo   docker-ps          Show container status.
clean: ## Clean generated build files.
	$(MVNW) clean
compile: ## Compile the service.
	$(MVNW) compile
build: ## Package the service and run tests.
	$(MVNW) package
test: ## Run the test suite.
	$(MVNW) test
test-architecture: ## Run architecture tests.
	$(MVNW) -Dtest=ArchitectureTest test
verify: ## Run clean verification and coverage checks.
	$(MVNW) clean verify
run: ## Start the application.
	$(MVNW) spring-boot:run
docker-up: ## Start local containers.
	docker compose up -d
docker-down: ## Stop containers without removing them.
	docker compose stop
docker-logs: ## Follow container logs.
	docker compose logs -f
docker-ps: ## Show container status.
	docker compose ps
