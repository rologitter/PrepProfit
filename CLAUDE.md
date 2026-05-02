# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./mvnw clean package

# Run
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=PrepProfitApplicationTests

# Run a single test method
./mvnw test -Dtest=PrepProfitApplicationTests#contextLoads
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Stack

- **Java 25**, **Spring Boot 4.0.6**
- **Spring Web MVC** — REST API layer
- **Spring Data JPA** + **PostgreSQL** — persistence
- **Spring Security** — authentication/authorization
- **Spring Actuator** — health and metrics endpoints
- **Lombok** — boilerplate reduction (processed at compile time via annotation processor; configured in `pom.xml`)

## Architecture

Early-stage skeleton. The only source files are:
- `PrepProfitApplication.java` — standard `@SpringBootApplication` entry point
- `application.yaml` — minimal config (app name only; database and security config still needed)

As the application grows, follow standard Spring layering: `controller` → `service` → `repository` (Spring Data JPA interfaces) → entity classes. The base package is `org.orojo.prepprofit`.

## Key setup notes

- A running **PostgreSQL** instance is required; the `contextLoads` test will fail without a configured datasource. Add `spring.datasource.*` properties to `application.yaml` (or a local `application-local.yaml`) before running.
- Spring Security is on the classpath and will lock down all endpoints by default until a `SecurityFilterChain` bean is defined.
