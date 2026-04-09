# Microservices System — Analysis and Design
Use Case: Phát hiện hành vi gian lận trong thi cử.

## 1. Problem Statement
- **Domain**: Exam Proctoring System (Giám sát thi cử bằng AI)
- **Problem**: Hệ thống cần:

      - Quản lý các mô hình AI đã huấn luyện
      - Cho phép huấn luyện mô hình nhận dạng hành vi gian lận từ video
      - Thống kê hiệu suất mô hình để đánh giá chất lượng

- **Users/Actors**: *Admin (quản lý mô hình), System (AI training + analytics service)*
- **Scope**: Quản lý mô hình đã huấn luyện, Huấn luyện mô hình nhận dạng hành vi, Thống kê mô hình học.

## 2. Service-Oriented Analysis
### 2.1 Business Process Decomposition

| Step | Activity                        | Actor      | Description |
|------|---------------------------------|------------|-------------|
| 1    | Upload dataset| Admin| Tải video/images để train |
| 2    | Train model| System| Huấn luyện model nhận dạng hành vi|
| 3    | Lưu model| System| Lưu model + metadata|
| 4    | Quản lý model| Admin| Xem, xóa, cập nhật model|
| 5    | Thống kê hiệu suất| System| Tính accuracy, loss, precision|

### 2.2 Entity Identification

| Entity|Attributes  | Owned By |
|-------|------|---------|
| Model       | id, name, version, status, accuracy, createdAt          |
| TrainingJob | id, modelId, datasetPath, status, startedAt, finishedAt |
| Dataset     | id, name, type (video/image), size, path                |
| Metrics     | id, modelId, accuracy, precision, recall, loss          |


### 2.3 Service Candidate Identification

- **Model Service** → quản lý mô hình đã train
- **Training Service** → huấn luyện model
- **Analytics Service** → thống kê model

---

## 3. Service-Oriented Design

### 3.1 Service Inventory
| Service           | Responsibility              | Type    |
| ----------------- | --------------------------- | ------- |
| Model Service     | CRUD mô hình đã huấn luyện  | Entity  |
| Training Service  | Huấn luyện model từ dataset | Task    |
| Analytics Service | Thống kê & đánh giá model   | Utility |

### 3.2 Service Capabilities (Interface Design)

#### Communication Protocol

- **Client → Gateway:** REST (HTTP/JSON)
- **Gateway ↔ Services:** REST (HTTP/JSON)
- **Service ↔ Service:** REST (HTTP/JSON) + Events

#### Model Service

- GET    /api/models              → list models
- POST   /api/models              → create model metadata
- GET    /api/models/{id}         → get model
- DELETE /api/models/{id}         → delete model
- PUT    /api/models/{id}         → update model
#### Trainning Service

- POST   /api/training/start      → start training
- GET    /api/training/{id}       → get training status
- POST   /api/training/stop       → stop training
#### Analytics Service

- GET /api/analytics/models/{id}     → metrics of model
- GET /api/analytics/summary        → overall stats

### 3.3 Service Interactions

Describe the collaboration patterns:

**Luồng huấn luyện model:**
```mermaid
sequenceDiagram
    participant A as Admin
    participant TR as Training Service
    participant M as Model Service
    participant AN as Analytics Service

    A->>TR: POST /training/start
    TR->>TR: Train model (AI process)
    TR->>M: Save model metadata
    TR->>AN: Save metrics (accuracy, loss)
    TR-->>A: Training completed
```

**Luồng xem thống kê:**
```mermaid
sequenceDiagram
    participant A as Admin
    participant AN as Analytics Service

    A->>AN: GET /analytics/models/{id}
    AN-->>A: accuracy, precision, recall
```
### 3.4 Data Ownership & Boundaries

| Data Entity | Owner Service | Access Pattern  |
|-------------|---------------|----------------|
| Model       | Model Service     |
| TrainingJob | Training Service  |
| Dataset     | Training Service  |
| Metrics     | Analytics Service |

---

## 4. API Specifications

Complete API definitions are in:
- [``]()

---

## 5. Data Model

Describe the data model for each service:
### Train Service — Data Model
```
Model
--------------------
id: UUID
name: string
version: string
status: string
accuracy: float
createdAt: datetime
```

```
TrainingJob
--------------------
id: UUID
modelId: UUID
datasetPath: string
status: string
startedAt: datetime
finishedAt: datetime
```

```
Metrics
--------------------
id: UUID
modelId: UUID
accuracy: float
precision: float
recall: float
loss: float
```

## 6. Non-Functional Requirements

| Requirement | Description                         |
| ----------- | ----------------------------------- |
| Performance | Training async (background job)     |
| Scalability | Có thể train nhiều model song song  |
| Storage     | Lưu model file (S3 / local / MinIO) |
| Security    | Auth + phân quyền admin             |
