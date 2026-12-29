---
name: implement-endpoint
description: Adds or changes a REST endpoint in the Fototeka backend together with its Angular service. Use when a feature needs a new endpoint or a changed request or response. Do not use for styling or for migrations without an API change.
---
# Implement an endpoint

1. Find the acceptance criteria in `docs/user-stories.md` and the columns in `docs/data-model.md`.
2. Write a failing test in `backend/src/test/kotlin/com/fototeka/StoreFlowTest.kt`. Use `StoreClient` and a camera no other test uses.
3. Add the request and response DTOs, the mapping extension, the service method and the controller method, in the module that owns the data.
4. If the endpoint is not public, check its rule in `SecurityConfiguration`.
5. Run `./gradlew test` until it passes.
6. Mirror the change in `frontend/src/app/data-access/<module>/interfaces.ts` and `services.ts`, using the same names.
7. Run `npm run build` in `frontend/`.
