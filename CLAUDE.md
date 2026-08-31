# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Spring PetClinic — a Spring Boot + Thymeleaf sample application (Java 17+, built with either Maven or Gradle). It manages veterinary clinic owners, pets, and visits.

## Common commands

Use Maven wrapper (`./mvnw` / `mvnw.cmd`) or Gradle wrapper (`./gradlew` / `gradlew.bat`) — both are supported and kept in sync.

```bash
# Run the app (default H2 in-memory DB, seeded at startup) — http://localhost:8080
./mvnw spring-boot:run
./gradlew bootRun

# Build
./mvnw package
./gradlew build

# Run the full test suite
./mvnw test
./gradlew test

# Run a single test class
./mvnw test -Dtest=OwnerControllerTests
./gradlew test --tests "org.springframework.samples.petclinic.owner.OwnerControllerTests"

# Run a single test method
./mvnw test -Dtest=OwnerControllerTests#testInitCreationForm
./gradlew test --tests "org.springframework.samples.petclinic.owner.OwnerControllerTests.testInitCreationForm"
```

Code style/formatting is enforced via the `spring-javaformat` plugin and Checkstyle, both bound to the `validate`/build lifecycle — a plain `mvn package`/`gradle build` will fail on style violations.

```bash
# Auto-format code to satisfy spring-javaformat before committing
./mvnw spring-javaformat:apply
./gradlew format
```

CSS: `petclinic.css` (under `src/main/resources/static/resources/css`) is generated from SCSS (`src/main/scss`) plus Bootstrap. After editing `.scss`, regenerate with the Maven `css` profile (no Gradle equivalent):

```bash
./mvnw package -P css
```

## Database configuration

Default profile uses in-memory H2, reseeded from `src/main/resources/db/h2/{schema,data}.sql` on every start; H2 console at `/h2-console` (JDBC URL and UUID printed at startup). MySQL and PostgreSQL are also supported via Spring profiles (`spring.profiles.active=mysql|postgres`), each with matching schema/data SQL under `src/main/resources/db/{mysql,postgres}` and property files `application-{mysql,postgres}.properties`. `docker-compose.yml` has services named after each profile (`docker compose up mysql`).

For fast local iteration against a specific database, use the `main()` test-application entry points instead of changing profiles by hand: `PetClinicIntegrationTests` (H2 + Devtools), `MysqlTestApplication` (Testcontainers-backed MySQL), `PostgresIntegrationTests` (Docker Compose-backed Postgres).

## Architecture

Classic Spring MVC + Thymeleaf server-rendered app, organized by feature package under `org.springframework.samples.petclinic`, not by layer:

- `owner/` — the core domain: `Owner`, `Pet`, `PetType`, `Visit` entities plus their controllers (`OwnerController`, `PetController`, `VisitController`) and `OwnerRepository`/`PetTypeRepository` (Spring Data JPA). Package-private classes are the norm here — controllers and validators are not `public`.
- `vet/` — `Vet`/`Specialty` entities, `VetController`, `VetRepository`, cached via `CacheConfiguration` (JCache/Caffeine) since the vet list rarely changes.
- `model/` — shared base classes (`BaseEntity`, `NamedEntity`, `Person`) that other entities extend.
- `system/` — cross-cutting concerns: `CacheConfiguration`, `WebConfiguration`, `WelcomeController` (home page), `CrashController` (deliberate error-page demo endpoint).
- Views are Thymeleaf templates under `src/main/resources/templates`, grouped to mirror the controller packages (`owners/`, `pets/`, `vets/`); shared layout/fragments live in `templates/fragments`.
- Entity IDs and validation binding: controllers use `@InitBinder` to disallow binding the `id` field directly from form input (see `OwnerController.setAllowedFields`) — follow this pattern for any new form-backed controller to avoid mass-assignment of primary keys.

### Internationalization

`messages/messages*.properties` back all user-facing strings; `messages_en.properties` intentionally stays unpopulated (English falls back to the base `messages.properties`). `I18nPropertiesSyncTest` enforces two things at test time and will fail the build if violated:
1. No hardcoded (non-`th:text`/`#{...}`) text literals in HTML templates or main-source Java.
2. Every locale's properties file has the same keys as the base `messages.properties` (except `messages_en.properties`).

When adding or changing any user-facing string, update `messages.properties` and mirror the key in every other locale file.

### Testing layout

`src/test/java` mirrors the `src/main/java` package structure. Notable non-standard tests:
- `PetClinicConcurrencyTests` — concurrency-specific scenarios.
- `MySqlIntegrationTests` / `PostgresIntegrationTests` — real-database integration tests (Testcontainers / Docker Compose), separate from the default H2-backed unit/slice tests.
- `src/test/jmeter/petclinic_test_plan.jmx` — JMeter load test plan (not run by the standard test task).
