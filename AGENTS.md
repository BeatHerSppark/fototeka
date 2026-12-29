# Fototeka

An online store for unique used cameras. Kotlin and Spring Boot in `backend/`, Angular in `frontend/`.

Read `docs/data-model.md` before changing a table, and `docs/user-stories.md` before changing a flow. They follow the project's design documents, so do not invent new columns or statuses.

## Backend

- One package per module under `com.fototeka`: `api`, `web/request`, `web/response`, `web/extensions`, `core/domain`, `core/repository`, `core/service`, `core/dto`.
- Controllers only map and delegate. Business rules live in services, state changes in entities (`Device.reserve`, `Shipment.moveTo`).
- Never return an entity from a controller. Name DTOs `{Entity}Request` and `{Entity}Response` and convert with extension functions.
- Throw a `FototekaException` subclass for business errors. Its message is shown to the customer.
- Schema changes are new Flyway migrations. Never edit one that was already deployed.
- Lock articles with `findByIdForUpdate` before changing their stock.
- Take the time from the injected `Clock`, so tests can move it.
- Do not poll the database on a schedule. It keeps the free Neon database awake and uses up its hours.

## Frontend

- `data-access/<module>/` mirrors the backend by hand. When a controller or DTO changes, change `services.ts` and `interfaces.ts` to match.
- Components never use `HttpClient` directly.
- Use signals, `rxResource` for loading and signal stores for shared state.
- Prices come from the server. Never calculate a discount in the browser.
- Show money with the `mkd` pipe and dates with the `storeDate` pipe.

## Checks

Run `./gradlew test` in `backend/` and `npm run build` in `frontend/` before committing.

## Secrets

The database string, JWT secret and manager password come from environment variables. Never commit them.
