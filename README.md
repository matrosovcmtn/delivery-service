# Delivery Calculator

[![CI](https://github.com/matrosovcmtn/delivery-service/actions/workflows/ci.yml/badge.svg)](https://github.com/matrosovcmtn/delivery-service/actions/workflows/ci.yml)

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
- Traces: http://localhost:16686 (Jaeger)

## Development

**Backend** — the recommended flow is plain `spring-boot:run`: Spring Boot's
Docker Compose support reads `backend/compose.yaml` and starts/stops a
Postgres container for you, no manual database setup:

```bash
cd backend && ./mvnw spring-boot:run
```

Tracing is off unless a collector is configured. The compose stack points at
its own Jaeger; for `spring-boot:run` (which starts Jaeger from
`backend/compose.yaml`) export the endpoint yourself:

```bash
export MANAGEMENT_OPENTELEMETRY_TRACING_EXPORT_OTLP_ENDPOINT=http://localhost:4318/v1/traces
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

## What this project demonstrates

- **Hexagonal architecture** — the pricing engine is plain Java with zero
  framework imports; Spring, JPA and HTTP live in adapters around it. Domain
  tests run in milliseconds without a Spring context.
- **Money done right** — integer minor units end to end, and a `Quote`
  invariant guarantees the breakdown always sums to the total.
- **Data-driven pricing** — every rate, coefficient and floor lives in
  Postgres (Flyway-migrated); changing the business model is a data change.
- **Contract-first API** — OpenAPI generated from the code, the TypeScript
  client generated from the spec, errors as RFC 7807 problem details.
- **A real testing pyramid** — domain unit tests, web-slice tests, and
  Testcontainers integration tests against real Postgres (fresh container
  per class); CI-runnable with only Docker as a prerequisite.
- **Virtual threads** — `spring.threads.virtual.enabled=true`. Honestly: at
  this traffic volume you'd never notice. The point is the mechanism —
  request threads stop pinning a platform thread while blocked on JDBC, so
  throughput under blocking I/O scales with load instead of with pool size.
- **Observability** — OpenTelemetry tracing (HTTP and JDBC spans) exported
  to Jaeger from the compose stack, ECS-format JSON logs in containers
  (human-readable locally), health and metrics via Actuator.

## Telegram bot

The same calculator is reachable as a Telegram bot (@bg_delivery_bot) — a
second inbound adapter in the same process, calling the same use case as the
REST API. It is registered only when `APP_TELEGRAM_BOT_TOKEN` is set, so
local runs, tests and CI need no secret.

## Tests

```bash
cd backend && ./mvnw verify     # unit + integration (needs Docker for Testcontainers)
cd frontend && npm test
```
