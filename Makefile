.DEFAULT_GOAL := help

SERVICE_DIR := services/sports-catalog-service
COMPOSE := docker compose -f $(SERVICE_DIR)/compose.yaml
ifeq ($(OS),Windows_NT)
MVNW := mvnw.cmd
else
MVNW := ./mvnw
endif

.PHONY: help clean compile build test test-architecture verify run docker-up docker-down docker-logs docker-ps

help: ## Show commands for sports-catalog-service.
	@echo Commands for sports-catalog-service:
	@echo   make help         Show this help.
	@echo   make clean        Clean generated build files.
	@echo   make compile      Compile the service.
	@echo   make build        Package the service and run tests.
	@echo   make test         Run the test suite.
	@echo   make test-architecture  Run architecture tests.
	@echo   make verify       Run verification, including coverage checks.
	@echo   make run          Start the application locally.
	@echo   make docker-up    Start local containers.
	@echo   make docker-down  Stop and remove local containers and networks.
	@echo   make docker-logs  Follow local container logs.
	@echo   make docker-ps    Show local container status.

clean: ## Clean generated build files for sports-catalog-service.
	cd $(SERVICE_DIR) && $(MVNW) clean

compile: ## Compile sports-catalog-service.
	cd $(SERVICE_DIR) && $(MVNW) compile

build: ## Package sports-catalog-service and run tests.
	cd $(SERVICE_DIR) && $(MVNW) package

test: ## Run the sports-catalog-service test suite.
	cd $(SERVICE_DIR) && $(MVNW) test

test-architecture: ## Run sports-catalog-service architecture tests.
	cd $(SERVICE_DIR) && $(MVNW) -Dtest=ArchitectureTest test

verify: ## Run sports-catalog-service verification and coverage checks.
	cd $(SERVICE_DIR) && $(MVNW) verify

run: ## Start sports-catalog-service locally.
	cd $(SERVICE_DIR) && $(MVNW) spring-boot:run

docker-up: ## Start the sports-catalog-service local containers.
	$(COMPOSE) up -d

docker-down: ## Stop and remove sports-catalog-service containers and networks.
	$(COMPOSE) down

docker-logs: ## Follow sports-catalog-service container logs.
	$(COMPOSE) logs -f

docker-ps: ## Show sports-catalog-service container status.
	$(COMPOSE) ps
