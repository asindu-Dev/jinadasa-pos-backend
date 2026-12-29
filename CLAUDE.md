# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Spring Boot REST API for the Jinadasa Hotel point-of-sale system. It runs with MySQL on one counter computer without internet. The React frontend is a separate Git repository in `../Jinadasa-pos/`. The nested `jinadasa_pos/` folder contains only `HELP.md`; the source is in `src/`.

Before implementing a feature, read `../docs/spec.md` for behaviour (requirement codes such as ORD-7) and `../docs/architecture.md` for structure, API permissions and database rules. Where they differ, `architecture.md` takes priority. The docs are outside this repository, so they are missing if only this project was cloned.

**Current state (2026-12-29):** all features in the spec are implemented. `README.md` covers setup, installation and backups.

## Commands

Java 17. Use `mvnw.cmd` in PowerShell.

```bash
./mvnw spring-boot:run
./mvnw test
./mvnw test -Dtest=ClassName#methodName   # single test
```

- The application reads `local.properties` (see `local.properties.example`), which is never committed.
- Tests need MySQL and empty the database in `TEST_DB_URL`, whose name must end in `_test`. Set `TEST_DB_PASSWORD`. Extend `IntegrationTest`, or `MenuFixture` for tests that need dishes with recipes.
- `scripts/build-production.ps1` builds the frontend and packs both into `target/jinadasa-pos.war`. Plain `mvnw package` leaves the frontend out.

## Git workflow

- Never develop a feature directly on `development` or `main`. Create a branch from an up-to-date `development`, named `feat/<feature-name>` in lowercase with hyphens, such as `feat/order-checkout`.
- If a feature also changes the frontend, use the same branch name in both repositories and commit in each separately.
- Make small commits, each with one complete change that builds. Do not mix unrelated changes.
- Write messages as `type: short description`, such as `feat: add discount dialog`. Types are `feat`, `fix`, `refactor`, `test`, `docs` and `chore`.
- Do not rewrite history that has been pushed.

## Layers

Packages are organised by layer under `com.asindu.jinadasa_pos`:

controller -> request DTO -> service interface -> `service/impl` -> repository -> entity, returning through a mapper as a response DTO.

- Controllers validate the DTO and call one service. They contain no business rules and never use repositories.
- Entities never leave the service layer. Mappers are hand-written, and DTOs are records.
- `@Transactional` belongs in `ServiceImpl`. `spring.jpa.open-in-view` is `false`.
- Services throw custom exceptions. `GlobalExceptionHandler` converts them to the standard error JSON, so controllers have no `try/catch`.

## Business rules

- **Stock is raw ingredients, not dishes.** Each variant and extra has a recipe, and a sale deducts its ingredients. Only `StockService` changes quantities, and every change writes a stock movement. Low stock warns but never blocks a sale, so quantities can be negative.
- **`PricingService` holds the order calculations** from spec section 5.3.
- **Orders are snapshots.** Names, prices, ingredient quantities and costs are copied into the order. Reports and cancellations use those copies, never current prices or recipes.
- **Checkout is one transaction.** A unique request key prevents duplicates: a repeated key returns the existing order. Lock ingredients in ID order, then the `bill_counter` row. The server calculates all totals and rejects the order if they differ from the total shown to the cashier.
- **Completed orders and purchases are not edited.** Orders are cancelled, and purchases are corrected with adjustments.
- Records with history are deactivated, not deleted.

## Security rules

- Login is a 12-hour HS256 JWT in the `Authorization` header, using Spring Security's own JWT support. There is no session or CSRF protection.
- Check the user's active flag, role and `token_version` in the database on every request.
- Everything under `/api` except login needs a token. Deny by default, and mark owner-only methods with `@PreAuthorize("hasRole('OWNER')")`.
- **Costs and profit never reach cashiers.** Use separate response DTOs, such as `OrderResponse` and `OrderOwnerResponse`.
- **A 401 makes the frontend sign the user out.** A wrong owner password during discount approval must therefore return 422.
- CORS allows only the addresses in `APP_CORS_ALLOWED_ORIGINS`, never `*`. It is needed only for the Vite dev server, because this application serves the React build in production.

## Data rules

- Use `BigDecimal` for money and quantities: `DECIMAL(12,2)` for money, `DECIMAL(14,3)` for quantities, `DECIMAL(16,6)` for unit costs.
- All amounts are Sri Lankan rupees. The API returns them as plain numbers, and the frontend adds `Rs.`. Any text the backend writes, such as an error message, uses `Rs. 1,620.00`, never `LKR`, `₨` or `$`.
- Get the current time from the `Clock` bean, set to `Asia/Colombo`.
- Only Flyway changes the schema, and Hibernate uses `ddl-auto=validate`. Never edit a migration that has been used.
- Database tests use MySQL, not an in-memory database, because locking and decimals can behave differently.

## Dependency names

Spring Boot 4 renamed several starters, so older examples may be wrong. For JWT, use `spring-boot-starter-security-oauth2-resource-server`. For migrations, use `spring-boot-starter-flyway` with `org.flywaydb:flyway-mysql`.
