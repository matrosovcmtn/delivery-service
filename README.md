# Delivery Calculator

Price calculator for a courier delivery service in Serbia: pick origin and
destination city, load size and urgency — get a price quote with a full
breakdown and a Telegram deep link to place the order.

Spring Boot 4 / Java 25 backend, React + TypeScript frontend, PostgreSQL.

> Work in progress — prices outside Belgrade same-city delivery are
> placeholders until the real tariffs are confirmed.

## Run

```bash
cp .env.example .env   # optional — every value has a default
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080 (Swagger UI at `/swagger-ui.html`)

## Development

**Backend** — the recommended flow is plain `spring-boot:run`: Spring Boot's
Docker Compose support reads `backend/compose.yaml` and starts/stops a
Postgres container for you, no manual database setup:

```bash
cd backend && ./mvnw spring-boot:run
```

**Frontend** — Vite dev server with hot reload, proxying `/api` to
`localhost:8080`:

```bash
cd frontend && npm install && npm run dev
```

**Whole stack in containers** — `docker compose watch` (or
`docker compose up --watch`) rebuilds the backend/frontend images when
sources change and hot-swaps `nginx.conf` without a rebuild. Rebuilding an
image per change is noticeably slower than Vite's hot reload, so for tight
frontend loops prefer the dev server above; watch mode shines when you want
the whole stack running exactly as deployed.

**API client** — types are generated from the backend's OpenAPI spec; never
edit `frontend/src/api/schema.d.ts` by hand. To regenerate after a contract
change (with the backend running):

```bash
cd frontend
curl -s http://localhost:8080/v3/api-docs -o openapi.json
npm run generate:api
```

## Tests

```bash
cd backend && ./mvnw verify     # unit + integration (needs Docker for Testcontainers)
cd frontend && npm test
```
