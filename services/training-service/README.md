# Training Service

Training Service quan ly training job bat dong bo trong he thong ai-proctoring-system.

## Tech stack
- Java 17
- Spring Boot 3
- Spring Data JPA + PostgreSQL
- Redis queue
- MinIO
- Lombok
- Springdoc OpenAPI

## Cau truc thu muc
```
services/training-service/
  src/main/java/com/aiproctoring/trainingservice/
    config/
    controller/
    dto/
    entity/
    exception/
    repository/
    service/
  src/main/resources/
  src/test/java/com/aiproctoring/trainingservice/
```

## Bien moi truong
- Database: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- Redis: `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`
- MinIO: `MINIO_ENDPOINT`, `MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD`, `MINIO_BUCKET`
- External APIs: `MODEL_SERVICE_URL`, `ANALYTICS_SERVICE_URL`
- Eureka: `EUREKA_SERVER_URL`, `EUREKA_ENABLED`, `EUREKA_REGISTER`, `EUREKA_FETCH_REGISTRY`

## API
- `GET /health`
- `POST /training/start`
- `GET /training/{id}`
- `GET /training`
- `POST /training/{id}/stop`
- `GET /training/{id}/logs`

Swagger UI: `http://localhost:5002/swagger-ui.html`
OpenAPI JSON: `http://localhost:5002/v3/api-docs`

## Training flow
1. API `POST /training/start` tao job voi trang thai `PENDING`.
2. Job duoc push vao Redis queue.
3. Worker consume queue va chay training bat dong bo (`@Async`).
4. Service cap nhat trang thai `RUNNING`, tien do (`progress`) va logs.
5. Sau khi train xong:
   - Upload model file len MinIO.
   - Goi Model Service `POST /api/models` de luu metadata model.
   - Goi Analytics Service `POST /api/analytics` de luu accuracy/loss.
6. Job duoc cap nhat `COMPLETED` hoac `FAILED` neu co loi.

## Chay local
```bash
cd services/training-service
mvn spring-boot:run
```

## Chay test
```bash
cd services/training-service
mvn test
```

## Chay voi Docker Compose
Tu root project:
```bash
docker compose --env-file .env up --build training-service training-db training-redis
```