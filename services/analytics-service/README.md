# Analytics Service

Microservice thống kê và phân tích hiệu suất các model AI trong hệ thống ai-proctoring-system.

## Tech stack
- Java 17
- Spring Boot 3
- Spring Data JPA + PostgreSQL
- Redis (cache)
- Lombok
- Springdoc OpenAPI

## Cấu trúc thư mục
```
services/analytics-service/
  src/main/java/com/aiproctoring/analyticsservice/
    config/         - CacheConfig, OpenApiConfig
    controller/     - AnalyticsController, HealthController
    dto/            - MetricsRequestDto, MetricsResponseDto, AnalyticsSummaryDto, ChartDataDto
    entity/         - Metrics
    exception/      - GlobalExceptionHandler, ResourceNotFoundException, ApiErrorResponse
    repository/     - MetricsRepository
    service/        - AnalyticsService (interface), AnalyticsServiceImpl
  src/main/resources/
    application.yml
  src/test/java/com/aiproctoring/analyticsservice/
    controller/     - AnalyticsControllerTest
    service/        - AnalyticsServiceImplTest
```

## Biến môi trường
| Biến | Mô tả | Mặc định |
|------|--------|----------|
| `DB_HOST` | Host PostgreSQL | localhost |
| `DB_PORT` | Port PostgreSQL | 5432 |
| `DB_NAME` | Tên database | analyticsdb |
| `DB_USER` | Username DB | postgres |
| `DB_PASSWORD` | Mật khẩu DB | postgres |
| `ANALYTICS_REDIS_HOST` | Host Redis cache | localhost |
| `ANALYTICS_REDIS_PORT` | Port Redis | 6379 |
| `ANALYTICS_REDIS_PASSWORD` | Mật khẩu Redis | (trống) |
| `EUREKA_SERVER_URL` | URL Eureka Server | http://localhost:8761/eureka |

## API endpoints

| Method | Path | Mô tả |
|--------|------|--------|
| GET | `/health` | Health check |
| POST | `/analytics` | Lưu metrics từ Training Service |
| GET | `/analytics` | Danh sách metrics (phân trang + lọc) |
| GET | `/analytics/{id}` (DELETE) | Xoá metrics |
| GET | `/analytics/models/{modelId}` | Metrics của một model (cached) |
| GET | `/analytics/summary` | Thống kê tổng quan |
| GET | `/analytics/top-models` | Xếp hạng model theo accuracy |
| GET | `/analytics/chart-data` | Dữ liệu biểu đồ cho dashboard |

Swagger UI: `http://localhost:5003/swagger-ui.html`  
OpenAPI JSON: `http://localhost:5003/v3/api-docs`

## Giải thích metrics

| Metric | Ý nghĩa | Dải giá trị |
|--------|---------|------------|
| `accuracy` | Tỷ lệ dự đoán đúng / tổng mẫu | 0 – 1 |
| `precision` | Trong các kết quả dự đoán Positive, bao nhiêu thực sự là Positive | 0 – 1 |
| `recall` | Trong các mẫu Positive thực sự, bao nhiêu được phát hiện đúng | 0 – 1 |
| `loss` | Mức độ sai lệch của model trong quá trình training (càng thấp càng tốt) | ≥ 0 |

## Tính năng nổi bật

### Cache Redis
- `GET /analytics/models/{modelId}` được cache 5 phút.
- Cache bị xoá khi có metrics mới được lưu hoặc khi xoá metrics.

### Phân trang
```
GET /analytics?page=0&size=10
```

### Lọc theo accuracy
```
GET /analytics?minAccuracy=0.8
```

### Xếp hạng
```
GET /analytics/top-models?limit=5
```

### Dữ liệu biểu đồ
```
GET /analytics/chart-data
```
Trả về các mảng giá trị theo thứ tự thời gian, phù hợp để vẽ biểu đồ trên frontend.

## Chạy local
```bash
cd services/analytics-service
mvn spring-boot:run
```

## Chạy test
```bash
cd services/analytics-service
mvn test
```

## Chạy với Docker Compose
```bash
docker compose --env-file .env up --build analytics-service analytics-db analytics-redis
```
