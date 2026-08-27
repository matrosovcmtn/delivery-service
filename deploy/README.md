# Deployment

The stack runs from prebuilt images so the target host needs neither a JDK nor
Node — only Docker. Images are built locally for the host's architecture and
streamed over SSH.

## Build and ship images

```bash
docker buildx build --platform linux/amd64 -t delivery-calc-backend:latest --load ./backend
docker buildx build --platform linux/amd64 -t delivery-calc-frontend:latest --load ./frontend

docker save delivery-calc-backend:latest delivery-calc-frontend:latest \
  | gzip | ssh root@HOST 'gunzip | docker load'
```

## Configure and run on the host

```bash
scp deploy/docker-compose.prod.yml root@HOST:/opt/delivery-calculator/docker-compose.yml
ssh root@HOST
cd /opt/delivery-calculator
cp .env.example .env   # then set POSTGRES_PASSWORD and PUBLIC_ORIGIN
docker compose up -d
```

`PUBLIC_PORT` (default 8090) is the only published port, so the stack can sit
alongside anything else on the host. `PUBLIC_ORIGIN` must match the URL the
browser uses — it is the CORS allow-list entry.

## Update to a new version

Rebuild and ship the images as above, then:

```bash
ssh root@HOST 'cd /opt/delivery-calculator && docker compose up -d'
```

Flyway applies any new migrations on backend startup; the database volume
survives image updates.
