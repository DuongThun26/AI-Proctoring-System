# Gateway Service

API Gateway cho he thong, route request den cac service dang ky trong Eureka va xu ly auth JWT.

## Port
- 8080

## Auth
- `POST /auth/login`
	- body: `{ "username": "admin", "password": "admin123" }`
	- response: `{ "token": "...", "role": "ADMIN" }`
- Moi endpoint nghiep vu yeu cau `Authorization: Bearer <token>` va role `ADMIN`.

## Route hien tai
- `/api/models/**` -> `lb://model-service`
- `/api/training/**` -> `lb://training-service` (rewrite ve `/training/**`)
- `/api/analytics/**` -> `lb://analytics-service` (rewrite ve `/analytics/**`)

## Public endpoints
- `GET /health`
- `POST /auth/login`

## Bien moi truong quan trong
- `ADMIN_USERNAME`
- `ADMIN_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_SECONDS`

## Run local
```bash
cd services/gateway-service
mvn spring-boot:run
```

## Run with Docker
```bash
docker compose --env-file .env up --build gateway
```
