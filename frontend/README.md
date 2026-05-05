# Frontend - AI Proctoring Admin

Frontend React cho he thong AI Proctoring. Toan bo chuc nang yeu cau dang nhap voi role `ADMIN`.

## Tech stack
- React 18
- React Router
- Vite

## Luong auth
1. User dang nhap tai man hinh `/login`.
2. Frontend goi `POST http://localhost:8080/auth/login`.
3. Gateway route request sang `user-service`, service nay tra JWT token + role.
4. Frontend luu token vao localStorage.
5. Moi request den API se gui `Authorization: Bearer <token>`.
6. Neu khong co token hoac role khong phai ADMIN, route se bi chan va chuyen ve `/login`.

## API duoc su dung
- Models: `/api/models`
- Training: `/api/training`
- Analytics: `/api/analytics`

## Chay local
```bash
cd frontend
npm install
npm run dev
```
Frontend mac dinh chay tai: `http://localhost:5173`

## Build production
```bash
npm run build
npm run preview
```

## Chay bang Docker Compose
Tu root project:
```bash
docker compose --env-file .env up --build frontend gateway
```
Frontend docker chay tai: `http://localhost:3000`

## Tai khoan admin mac dinh
- Username: `admin`
- Password: `admin123`

Co the thay doi trong file `.env`:
- `ADMIN_USERNAME`
- `ADMIN_PASSWORD`
