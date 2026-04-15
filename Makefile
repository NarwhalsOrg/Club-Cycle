# Makefile for managing Docker containers for development, staging, and production environments.

# Development environment
.PHONY: build-development
build-development: ## Build the development docker image.
	docker compose -f $(CURDIR)/docker/development/compose.yaml build

.PHONY: start-development
start-development: ## Start the development docker container.
	docker compose -f $(CURDIR)/docker/development/compose.yaml up -d

.PHONY: stop-development
stop-development: ## Stop the development docker container.
	docker compose -f $(CURDIR)/docker/development/compose.yaml down


# Staging environment
.PHONY: build-staging
build-staging: ## Build the staging docker image.
	docker compose -f $(CURDIR)/docker/staging/compose.yaml build ---no-cache

.PHONY: start-staging
start-staging: ## Start the staging docker container.
	docker compose -f $(CURDIR)/docker/staging/compose.yaml up -d

.PHONY: stop-staging
stop-staging: ## Stop the staging docker container.
	docker compose -f $(CURDIR)/docker/staging/compose.yaml down


# Production environment
.PHONY: build-production
build-production: ## Build the production docker image.
	docker compose -f $(CURDIR)/docker/production/compose.yaml build

.PHONY: start-production
start-production: ## Start the production docker container.
	docker compose -f $(CURDIR)/docker/production/compose.yaml up -d

.PHONY: stop-production
stop-production: ## Stop the production docker container.
	docker compose -f $(CURDIR)/docker/production/compose.yaml down

