.DEFAULT_GOAL := help
SERVICES := $(patsubst services/%/Makefile,%,$(wildcard services/*/Makefile))
GLOBAL_TARGETS := clean compile build test test-architecture test-api verify docker-up docker-down docker-ps
BLOCKING_TARGETS := run docker-logs
.PHONY: help services $(GLOBAL_TARGETS) $(BLOCKING_TARGETS)

help: ## Show global commands.
	@echo Global commands for all services, or select one with SERVICE=name:
	@echo   services           List discovered services.
	@echo   clean              Clean generated build files.
	@echo   compile            Compile services.
	@echo   build              Build services.
	@echo   test               Run tests.
	@echo   test-architecture  Run architecture tests.
	@echo   test-api           Run API tests.
	@echo   verify             Run complete verification.
	@echo   docker-up          Start local containers.
	@echo   docker-down        Stop local containers.
	@echo   docker-ps          Show container status.
	@echo   run                Start a service, requires SERVICE=name.
	@echo   docker-logs        Follow logs, requires SERVICE=name.
services: ## List discovered services.
	$(if $(SERVICES),,@$(error No services found under services/))
	@echo Discovered services: $(SERVICES)

$(GLOBAL_TARGETS) $(BLOCKING_TARGETS): ## Delegate to service Makefiles.
	$(if $(SERVICES),,@$(error No services found under services/))
	$(if $(and $(SERVICE),$(filter-out $(SERVICES),$(SERVICE))),@$(error Unknown service '$(SERVICE)'. Run make services),)
	$(if $(word 2,$(SERVICE)),@$(error Select exactly one service),)
	$(if $(and $(filter $@,$(BLOCKING_TARGETS)),$(if $(SERVICE),,yes)),@$(error $@ requires SERVICE=name. Run make services),)
	+$(foreach service,$(if $(SERVICE),$(SERVICE),$(SERVICES)),$(MAKE) -C services/$(service) $@ && )echo Completed $@
