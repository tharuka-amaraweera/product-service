# Run Product Service with Docker and Docker Compose

This guide shows how to run the service either with Docker Compose (recommended) or plain Docker.

- Prerequisites:
  - Docker Desktop running
  - .env in repo root (defaults provided). Compose auto-loads this file.

---
## Option A: Docker Compose (recommended)

Start (build + run)
- docker compose up --build -d

Verify
- docker compose ps
- docker compose logs product-service | tail
- curl http://localhost:${APP_PORT:-8081}/actuator/health  # expect {"status":"UP"}

Quick CRUD smoke
- Create:
  - curl -X POST http://localhost:${APP_PORT:-8081}/api/products \
    -H "Content-Type: application/json" \
    -d '{"sku":"SKU-1001","name":"Demo","description":"Test","price":19.99,"currency":"USD","status":"ACTIVE"}'
- Search:
  - curl "http://localhost:${APP_PORT:-8081}/api/products?q=Demo"

Stop / Clean
- Stop: docker compose down
- Full reset (removes DB volume): docker compose down -v

Overrides
- Edit .env to change DB_NAME, DB_USER, DB_PASSWORD, DB_PORT, APP_PORT. Re-run docker compose up -d.

Note
- If you see a warning that the compose "version" key is obsolete, it can be safely ignored or remove the line from docker-compose.yml to silence it.

---
## Option B: Plain Docker (without Compose)

Build image
- docker build -t product-service:dev .

Create network
- docker network create product-net || true

Start Postgres
- docker run -d --name product-db --network product-net \
  -e POSTGRES_DB=${DB_NAME:-productdb} \
  -e POSTGRES_USER=${DB_USER:-product} \
  -e POSTGRES_PASSWORD=${DB_PASSWORD:-product} \
  -p ${DB_PORT:-5432}:5432 postgres:16-alpine

Wait for DB (optional quick check)
- docker logs -f product-db  # Ctrl+C after ready, or wait ~5-10s

Start Product Service
- docker run -d --name product-service --network product-net \
  -e SPRING_PROFILES_ACTIVE=local \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://product-db:5432/${DB_NAME:-productdb} \
  -e SPRING_DATASOURCE_USERNAME=${DB_USER:-product} \
  -e SPRING_DATASOURCE_PASSWORD=${DB_PASSWORD:-product} \
  -p ${APP_PORT:-8081}:8081 product-service:dev

Verify
- curl http://localhost:${APP_PORT:-8081}/actuator/health  # expect {"status":"UP"}

Stop / Clean
- docker rm -f product-service product-db
- docker network rm product-net || true

---
## Troubleshooting
- Port already in use: change APP_PORT or DB_PORT in .env (Compose) or in -p mappings (plain Docker).
- App cannot connect to DB: ensure DB container is healthy and running (check logs), and the network name/host (postgres in Compose, product-db in plain Docker) matches the URL.
- Flyway errors on startup: remove volumes to reset local DB (docker compose down -v) or recreate DB container in plain Docker.

