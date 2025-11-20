# 🧬 Laboratory Management System

![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

> **Hệ thống quản lý phòng thí nghiệm hiện đại, bảo mật cao và dễ dàng mở rộng.**
> Dự án được xây dựng trên kiến trúc Layered Architecture, tích hợp DevOps với Docker và hỗ trợ cấu hình đa môi trường.

## 📖 Mục lục

- [Tính năng nổi bật](#-tính-năng-nổi-bật)
- [Kiến trúc & Công nghệ](#-kiến-trúc--công-nghệ)
- [Cấu trúc dự án](#-cấu-trúc-dự-án)
- [Quản lý Cấu hình (Spring Profiles)](#-quản-lý-cấu-hình-spring-profiles)
- [Hướng dẫn Cài đặt & Chạy](#-hướng-dẫn-cài-đặt--chạy)
  - [Thiết lập môi trường](#bước-1-thiết-lập-biến-môi-trường)
  - [Chạy Development](#cách-1-chạy-môi-trường-development-khuyên-dùng-khi-code)
  - [Chạy Deployment](#cách-2-chạy-môi-trường-deployment-full-docker)
- [Tài liệu API](#-tài-liệu-api)
- [Đóng góp](#-đóng-góp-contributing)

## ✨ Tính năng nổi bật

### 🔐 Authentication & Authorization
- Đăng nhập/Đăng ký bằng **JWT HS512**.
- **Refresh Token & Token Rotation** nâng cao bảo mật.
- **Logout an toàn** (token đưa vào blacklist trong Redis).
- Hỗ trợ **Role-Based Access Control** tùy chỉnh động.

### 👤 User Management
- CRUD người dùng
- Cập nhật profile cá nhân
- **Soft Delete** đảm bảo trace lịch sử

### 📧 Email Service
- Tích hợp SMTP Gmail
- Reset mật khẩu qua email kèm token (hết hạn sau 5 phút)

### 🛡 Audit Logging
- Ghi lại toàn bộ hành động quan trọng phục vụ kiểm tra & truy vết

### 🐳 DevOps Ready
- Multi-stage Docker build nhỏ gọn
- Docker Compose orchestration đầy đủ

## 🛠 Kiến trúc & Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Framework | Spring Boot 3.x, Spring Security |
| Database | PostgreSQL 16 |
| Cache / Session | Redis 7 |
| Build Tool | Maven |
| API Docs | OpenAPI 3.0 (Swagger UI) |
| Deployment | Docker, Docker Compose |

## 📂 Cấu trúc dự án

```text
LaboratoryManagement/
├── src/main/java/com/team4/LaboratoryManagement
│   ├── configuration         # Cấu hình ứng dụng (Security, Redis, OpenAPI...)
│   ├── controller            # REST API
│   ├── dto                   # Data Transfer Objects
│   ├── model                 # JPA Entities
│   ├── repository            # Data Access Layer
│   ├── service               # Business Logic
│   └── utils                 # Helper classes
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   ├── application-docker.properties
│   └── application-prod.properties
├── docker-compose.yaml
├── Dockerfile
├── .env.example
└── pom.xml
```

## ⚙️ Quản lý Cấu hình (Spring Profiles)

| Profile | File cấu hình | Mô tả |
|---|---|---|
| `dev` | `application-dev.properties` | Chạy local, kết nối localhost, SQL log bật, Hibernate update schema |
| `docker` | `application-docker.properties` | Chạy trong container |
| `prod` | `application-prod.properties` | Tối ưu production, tắt SQL log |

## 🚀 Hướng dẫn Cài đặt & Chạy

### Điều kiện
- Java 21+
- Docker & Docker Compose
- Maven (tuỳ chọn)

### **Bước 1: Thiết lập biến môi trường**

```bash
cp .env.example .env
```

Điền các thông tin bảo mật thật.

---

### 💻 Cách 1: Chạy Development

```bash
docker compose up -d postgres redis
mvn spring-boot:run
```

---

### 📦 Cách 2: Chạy Deployment

```bash
docker compose up -d --build
docker compose logs -f laboratory-service
docker compose down
```

---

## 📚 Tài liệu API

| Mục | URL |
|---|---|
| Swagger UI | http://localhost:8083/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8083/v3/api-docs |
| Health Check | http://localhost:8083/actuator/health |

---

## 🤝 Đóng góp

```bash
git checkout -b feature/TenTinhNang
git commit -m "Thêm tính năng X"
git push origin feature/TenTinhNang
```

---

© 2024 Team 4. All rights reserved.
