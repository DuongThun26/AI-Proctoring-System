# 🏗️ System Architecture

## 1. Overview

Hệ thống AI Exam Proctoring System là một nền tảng microservices hỗ trợ:

- Quản lý các mô hình AI đã huấn luyện
- Huấn luyện mô hình nhận dạng hành vi gian lận từ video
- Thống kê và đánh giá hiệu suất mô hình

Hệ thống giải quyết các vấn đề:

- Khó quản lý nhiều model AI khác nhau
- Training tốn thời gian, cần xử lý bất đồng bộ
- Thiếu công cụ đánh giá chất lượng model

**Target users**:

Admin – quản lý và huấn luyện mô hình AI

**Key quality attributes**:

- Scalability: Huấn luyện nhiều model song song
- Reliability: Không mất dữ liệu model và metrics
- Performance: API response < 200ms (training chạy async)
- Maintainability: Dễ thêm model mới, dataset mới

## 2. Architecture Style

Describe the architectural patterns and styles used:

- [x] Microservices  
- [x] API Gateway pattern    
- [x] Asynchronous processing (training job background) 
- [x] Database per service  

## 3. System Components

| Component                  | Responsibility                     | Tech Stack              | Port |
| -------------------------- | ---------------------------------- | ----------------------- | ---- |
| **Frontend (Web)**         | Giao diện quản lý model & training | React / Angular         | -    |
| **API Gateway**            | Routing, Auth                      | Spring Cloud Gateway    | 8080 |
| **Eureka Server**          | Service discovery                  | Netflix Eureka          | 8761 |
| **Model Service**          | Quản lý model đã huấn luyện        | Spring Boot             | 5001 |
| **Training Service**       | Huấn luyện model từ dataset        | Spring Boot + Python AI | 5002 |
| **Analytics Service**      | Thống kê và đánh giá model         | Spring Boot             | 5003 |
| **PostgreSQL (Model)**     | Lưu metadata model                 | PostgreSQL              | 5432 |
| **PostgreSQL (Training)**  | Lưu job training                   | PostgreSQL              | 5433 |
| **PostgreSQL (Analytics)** | Lưu metrics                        | PostgreSQL              | 5434 |
| **Storage (S3/MinIO)**     | Lưu model file (.pt, .h5, ...)     | MinIO / AWS S3          | -    |
| **Redis (Optional)**       | Queue / cache training             | Redis                   | 6379 |

---

## 4. Communication Patterns

Describe how services communicate:

- **Client** → Gateway: REST API
- **Gateway** → Services: REST
- **Training Service** → Model Service: REST (save model)
- **Training Service** → Analytics Service: REST (save metrics)
- **Async Processing**: Training chạy background (thread / queue)

## 5. Data Flow

Luồng huấn luyện model:

```
Admin → Web → API Gateway
→ Training Service (POST /training/start)
→ Training Service xử lý training (background)
→ Model Service (lưu model)
→ Analytics Service (lưu metrics)
→ Trả về trạng thái hoàn thành
```
Luồng xem thống kê: 
```
Admin → API Gateway
→ Analytics Service (GET /analytics/models/{id})
→ Trả về accuracy, precision, recall
```

## 6. Architecture Diagram

```mermaid
graph TD
    subgraph "Client Layer"
        U[Admin]
        WEB[Web App]
    end

    subgraph "API Layer"
        GW[API Gateway :8080]
        E[Eureka :8761]
    end

    subgraph "Microservices"
        MS[Model Service :5001]
        TR[Training Service :5002]
        AN[Analytics Service :5003]
    end

    subgraph "Data Layer"
        DBM[(Model DB)]
        DBT[(Training DB)]
        DBA[(Analytics DB)]
        S3[(Model Storage)]
    end

    U --> WEB
    WEB --> GW

    GW --> MS
    GW --> TR
    GW --> AN

    TR --> MS
    TR --> AN

    MS --> DBM
    TR --> DBT
    AN --> DBA

    MS --> S3
```

## 7. Deployment

- Dockerized toàn bộ services
- Chạy bằng docker-compose

## 8. Scalability & Fault Tolerance

Training Service:
- Chạy async → không block request
- Có thể scale nhiều instance

Model Service:
- Chủ yếu read → dễ cache
- Analytics Service:
- Read-heavy → tối ưu query

## 9. Observability & Monitoring

- Prometheus: metrics training time, accuracy
- Grafana: dashboard model performance
- Loki: log training
- Jaeger: trace flow training

**Monitoring chính**:
- Thời gian train model
- Accuracy trung bình
- Số lượng model đã train
- Tỉ lệ training thất bại