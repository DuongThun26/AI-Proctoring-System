# Eureka Server

Service discovery server cho he thong microservices.

## Port
- 8761

## Endpoints
- GET /health
- Eureka dashboard: /

## Run local
```bash
cd services/eureka-server
mvn spring-boot:run
```

## Run with Docker
```bash
docker compose --env-file .env up --build eureka-server
```
