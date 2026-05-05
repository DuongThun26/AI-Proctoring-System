# User Service

Microservice xac thuc nguoi dung cho he thong ai-proctoring-system.

## Cau truc thu muc
```
services/user-service/
  src/main/java/com/aiproctoring/userservice/
    controller/
    dto/
    service/
  src/main/resources/
```

## Port
- 5004

## API
- `POST /auth/login`
  - body: `{ "username": "admin", "password": "admin123" }`
  - response: `{ "token": "...", "role": "ADMIN" }`
- `POST /auth/register`
  - body: `{ "username": "newuser", "password": "secret" }`
  - response: `{ "username": "newuser", "role": "INVIGILATOR", "message": "Registered successfully" }`

## Luu tru du lieu
- User duoc luu trong PostgreSQL table `users` (khong con luu tam trong RAM).
- Tai khoan admin mac dinh duoc tao tu `ADMIN_USERNAME` va `ADMIN_PASSWORD` neu chua ton tai.

## Bien moi truong quan trong
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USER`
- `DB_PASSWORD`
- `ADMIN_USERNAME`
- `ADMIN_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_SECONDS`
- `EUREKA_SERVER_URL`

## Chay local
```bash
cd services/user-service
mvn spring-boot:run
```

## Chay voi Docker Compose
```bash
docker compose --env-file .env up --build user-service
```
