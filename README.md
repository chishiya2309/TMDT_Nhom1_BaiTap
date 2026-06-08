# Mini TMĐT - Spring Boot + React + MongoDB

Ứng dụng TMĐT thu nhỏ cho bài tập lớn: backend Spring Boot, frontend React Vite, database MongoDB, có JWT cơ bản, seed data, BNPL, phí ship, tính hoa hồng và rule gian lận.

## Chạy MongoDB

```bash
docker compose up -d mongodb
```

Hoặc chạy MongoDB local tại:

```text
mongodb://localhost:27017/mini_ecommerce
```

## Chạy Backend

```bash
cd backend
mvn spring-boot:run
```

Backend chạy tại `http://localhost:8080`.

## Chạy Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend chạy tại `http://localhost:5173`.

## Tài khoản demo

Tất cả tài khoản seed có mật khẩu `password123`.

| Username | Vai trò | Ghi chú |
| --- | --- | --- |
| `admin` | ADMIN | Xem dashboard và duyệt/hủy đơn gian lận |
| `buyer` | BUYER | Người mua thường |
| `subscriber` | BUYER | Có gói freeship |
| `newbuyer` | BUYER | Tài khoản mới, tạo đơn sẽ bị flag gian lận |
| `limited` | BUYER | Hạn mức BNPL thấp để test bị từ chối |

## API chính

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/users/me`
- `GET /api/products`
- `GET /api/products/{id}`
- `GET /api/products/{id}/recommendations`
- `POST /api/orders/buy-now`
- `GET /api/admin/dashboard`
- `GET /api/admin/orders/fraud`
- `PATCH /api/admin/orders/{id}/approve`
- `PATCH /api/admin/orders/{id}/cancel`

## Kiểm thử

```bash
cd backend
mvn test
```

```bash
cd frontend
npm run build
```
