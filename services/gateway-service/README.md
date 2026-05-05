# Gateway Service

API Gateway cho he thong, route request den cac service dang ky trong Eureka va kiem tra JWT cho cac API nghiep vu.

## Port
- 8080

## Auth
- Endpoint dang nhap `/auth/login` duoc route den `user-service`.
- Moi endpoint nghiep vu yeu cau `Authorization: Bearer <token>` va role `ADMIN`.

## Route hien tai
- `/auth/**` -> `lb://user-service`
- `/api/models/**` -> `lb://model-service`
- `/api/training/**` -> `lb://training-service` (rewrite ve `/training/**`)
- `/api/analytics/**` -> `lb://analytics-service` (rewrite ve `/analytics/**`)

## Public endpoints
- `GET /health`
- `POST /auth/login`

## Bien moi truong quan trong
- `JWT_SECRET`

## Run local
```bash
cd services/gateway-service
mvn spring-boot:run
```

## Run with Docker
```bash
docker compose --env-file .env up --build gateway
```
