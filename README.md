# Laboratory Management

## Mô tả
Project quản lý phòng thí nghiệm, được xây dựng bằng **Java** và **Spring Boot**.

## Công nghệ sử dụng
- Java 21+
- Spring Boot 3+
- Maven
- Redis
- Docker
- IntelliJ IDEA

## Cấu trúc project
LaboratoryManagement/
├─ src/
├─ pom.xml
├─ .gitignore
├─ docker-compose.yml
└─ README.md


## Cách chạy project

### 1. Chạy với Maven
```bash
mvn clean install
mvn spring-boot:run

### 1. Chạy với Docker
docker-compose up -d
