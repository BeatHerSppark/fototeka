# Fototeka

An online store for tested used cameras. Every camera is unique, so the store reserves it for 15 minutes while it is in a cart, recommends accessories that fit the model, and ships orders placed before 14:00 the same working day.

Student project. Payments, e-mails and couriers are simulated.

| Part | Technology |
|---|---|
| Frontend | Angular 22, NgRx Signals, Tailwind CSS |
| Backend | Kotlin, Spring Boot 4, Spring Security (JWT) |
| Database | PostgreSQL, Flyway migrations |
| Hosting | Vercel, Render, Neon |

## Run it locally

You need Docker, Java 21 and Node 24.

```bash
docker compose up -d
```

```bash
cd backend && MANAGER_EMAIL=manager@fototeka.test MANAGER_PASSWORD=local-manager ./gradlew bootRun
```

```bash
cd frontend && npm install && npm start
```

Open http://localhost:4200. The first start creates the schema and adds the products and demo orders. Sign in with the manager account above to see the admin pages.

Run the backend tests with `./gradlew test` in `backend/`. They start their own PostgreSQL in Docker.

## Structure

```
backend/src/main/kotlin/com/fototeka/<module>/
  api/                 controllers
  web/                 request and response DTOs, and extensions that map to them
  core/                domain, repositories, services
backend/src/main/resources/db/migration/
frontend/src/app/
  data-access/<module>/  interfaces.ts and services.ts, one method per controller endpoint
  core/                  stores, interceptors, guards
  shared/                components, pipes, labels
  pages/                 one folder per page
docs/                    data model, user stories, what is simulated
```

## Deploy

1. **Neon:** create a project in Frankfurt. In *Connect*, turn connection pooling off, choose *Java* and copy the `jdbc:postgresql://...` string.
2. **Render:** *New > Blueprint*, choose this repository. Enter `DATABASE_URL` (the string from Neon), `MANAGER_EMAIL` and `MANAGER_PASSWORD`.
3. **Vercel:** *Add New > Project*, choose this repository and set *Root Directory* to `frontend`.
4. If Render gave the service a different address than `fototeka-api.onrender.com`, change it in `frontend/vercel.json` and push.

The free Render service sleeps after 15 minutes without visitors, and the next visit waits for it to start. Open the site a few minutes before a demo.
