# Delivery Calculator

Price calculator for a courier delivery service in Serbia: pick origin and
destination city, load size and urgency — get a price quote with a full
breakdown and a Telegram deep link to place the order.

Spring Boot 4 / Java 25 backend, React + TypeScript frontend, PostgreSQL.

> Work in progress — prices in the seed data are placeholders until the real
> tariffs are confirmed.

## Run

```bash
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080

## Development

Backend (auto-starts a Postgres container via Docker Compose support):

```bash
cd backend && ./mvnw spring-boot:run
```

Frontend (the dev server proxies `/api` to `localhost:8080`):

```bash
cd frontend && npm install && npm run dev
```

The API client types are generated from the backend's OpenAPI spec — never
edit `frontend/src/api/schema.d.ts` by hand. To regenerate after a contract
change (with the backend running):

```bash
cd frontend
curl -s http://localhost:8080/v3/api-docs -o openapi.json
npm run generate:api
```

Tests:

```bash
cd backend && ./mvnw verify     # unit + integration (needs Docker)
cd frontend && npm test
```
