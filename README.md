# AI Proctoring System

He thong microservices cho bai toan AI Proctoring, gom quan ly model, training job, analytics va frontend admin dashboard.

## 1. Kien truc tong quan

- Eureka Server: service discovery
- Gateway Service: auth JWT + route den cac service
- Model Service: CRUD metadata model
- Training Service: quan ly training jobs, luu logs, day file len MinIO
- Analytics Service: thong ke metrics va dashboard data
- Frontend (React + Vite): giao dien quan tri
- Data layer: PostgreSQL, Redis, MinIO

## 2. Yeu cau moi truong

- Docker Desktop (khuyen nghi)
- Docker Compose

Neu chay local khong dung Docker:
- Java 17
- Maven 3.9+
- Node.js 18+

## 3. Chay nhanh bang Docker Compose (khuyen nghi)

Tai thu muc goc du an, chay:

```bash
docker-compose up -d --build
```

Kiem tra trang thai:

```bash
docker-compose ps
```

Tat he thong:

```bash
docker-compose down
```

## 4. URL truy cap sau khi chay

- Frontend: http://localhost:3000
- Gateway: http://localhost:8080
- Eureka Dashboard: http://localhost:8761
- MinIO API: http://localhost:9000
- MinIO Console: http://localhost:9001

Service APIs:
- Model Service: http://localhost:5001
- Training Service: http://localhost:5002
- Analytics Service: http://localhost:5003

Swagger:
- Model: http://localhost:5001/swagger-ui.html
- Training: http://localhost:5002/swagger-ui.html
- Analytics: http://localhost:5003/swagger-ui.html

## 5. Tai khoan mac dinh

- Username: admin
- Password: admin123

Khai bao trong file .env:
- ADMIN_USERNAME
- ADMIN_PASSWORD

## 6. Bien moi truong

Du an dung file .env o thu muc goc. Da co san gia tri local trong repository.

Luu y bao mat:
- Khong dung secret production trong .env local.
- Khi deploy that te, thay doi JWT_SECRET va toan bo password.

## 7. Chay frontend local (dev mode)

```bash
cd frontend
npm install
npm run dev
```

Frontend dev: http://localhost:5173

## 8. Chay tung service local (khong Docker)

Model service:

```bash
cd services/model-service
mvn spring-boot:run
```

Training service:

```bash
cd services/training-service
mvn spring-boot:run
```

Analytics service:

```bash
cd services/analytics-service
mvn spring-boot:run
```

Gateway service:

```bash
cd services/gateway-service
mvn spring-boot:run
```

Eureka server:

```bash
cd services/eureka-server
mvn spring-boot:run
```

## 9. Luu y ve training hien tai

Training flow hien tai dang mo phong de kiem thu end-to-end pipeline (queue, logs, MinIO, model metadata, analytics).

Neu can train AI that, can tich hop engine training thuc te (Python service, TensorFlow/PyTorch, job runner) vao Training Service.

## 10. Push len GitHub

```bash
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin <your-repo-url>
git push -u origin main
```
