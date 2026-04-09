# Model Service

Microservice quan ly metadata cho cac model AI trong he thong ai-proctoring-system.

## Tech stack
- Java 17
- Spring Boot 3
- Spring Data JPA
- PostgreSQL
- Lombok
- Springdoc OpenAPI

## Cau truc thu muc
```
services/model-service/
  src/main/java/com/aiproctoring/modelservice/
    config/
    controller/
    dto/
    entity/
    exception/
    repository/
    service/
  src/main/resources/
  src/test/java/com/aiproctoring/modelservice/
```

## Bien moi truong
Model service doc ket noi DB tu cac bien:
- DB_HOST
- DB_PORT
- DB_NAME
- DB_USER
- DB_PASSWORD

Bien cho service discovery (Eureka):
- EUREKA_SERVER_URL
- EUREKA_ENABLED
- EUREKA_REGISTER
- EUREKA_FETCH_REGISTRY

## API endpoints
Base path trong service: `/models`
Tuong thich gateway path: `/api/models`

- `GET /api/models/health`
- `GET /models`
- `GET /models/{id}`
- `POST /models`
- `PUT /models/{id}`
- `DELETE /models/{id}`

Swagger UI: `http://localhost:5001/swagger-ui.html`
OpenAPI JSON: `http://localhost:5001/v3/api-docs`

## Gateway + Eureka
- Service name tren Eureka: `model-service`
- Service tu dang ky vao Eureka qua `EUREKA_SERVER_URL`
- Gateway co the route theo service discovery: `lb://model-service`

Vi du route trong Gateway (Spring Cloud Gateway):
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: model-service
          uri: lb://model-service
          predicates:
            - Path=/api/models/**
```

## Chay local
```bash
cd services/model-service
mvn spring-boot:run
```

## Chay voi Docker Compose
Tu root project:
```bash
docker compose --env-file .env up --build model-service model-db
```

## Chay test
```bash
cd services/model-service
mvn test
```
