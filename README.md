# Credit Service — Backend (Spring Boot 3.2)

## Стек

| Технология            | Версия        |
|-----------------------|---------------|
| Java                  | 17            |
| Spring Boot           | 3.2.5         |
| Spring Security       | Basic Auth    |
| Spring Data JPA       | Hibernate 6   |
| PostgreSQL            | 16 (Docker)   |
| Springdoc OpenAPI     | 2.5.0 (Swagger UI) |
| Lombok                | latest        |

---

## Быстрый старт

### 1. Поднять PostgreSQL через Docker Compose

```bash
docker-compose up -d
```

Postgres будет доступен на `localhost:5432`, база `creditdb`, логин/пароль `postgres/postgres`.

### 2. Запустить приложение

```bash
./mvnw spring-boot:run
```

или собрать fat-jar:

```bash
./mvnw clean package -DskipTests
java -jar target/credit-service-1.0.0.jar
```

### 3. Swagger UI

```
http://localhost:8080/swagger-ui.html
```

Нажмите **Authorize** → введите логин/пароль для Basic Auth.

---

## Учётные данные

### Администратор (создаётся автоматически при первом запуске)

| Поле    | Значение       |
|---------|----------------|
| Логин   | `admin`        |
| Пароль  | `Admin@2025`   |

> Можно изменить в `application.yml` → `app.admin.password`

### Обычный пользователь

Регистрируется через `POST /api/auth/register` с БИН (12 символов) и паролем.

---

## Эндпоинты

| Метод | Путь                    | Доступ             | Описание                           |
|-------|-------------------------|--------------------|------------------------------------|
| POST  | `/api/auth/register`    | Публичный          | Регистрация пользователя           |
| POST  | `/api/applications`     | USER / ADMIN       | Подача заявки (вызывает ML)        |
| GET   | `/api/candidates/top`   | ADMIN only         | Кандидаты с ml_score > 60         |

---

## Конфигурация ML-сервиса

В `application.yml`:

```yaml
ml:
  service:
    url: http://localhost:8000/predict   # URL FastAPI-сервиса
    timeout-seconds: 10
```

---

## Переменные окружения (опционально)

Можно переопределить через env-переменные при деплое:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/creditdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
ML_SERVICE_URL=http://ml-service:8000/predict
APP_ADMIN_PASSWORD=YourSecurePassword
```

---

## Структура проекта

```
src/main/java/kz/example/creditservice/
├── config/
│   ├── OpenApiConfig.java        # Swagger / OpenAPI 3
│   ├── RestClientConfig.java     # RestClient для ML-сервиса
│   └── SecurityConfig.java       # Spring Security (Basic Auth, роли)
├── controller/
│   ├── AuthController.java       # POST /api/auth/register
│   ├── ApplicationController.java # POST /api/applications
│   └── CandidateController.java  # GET /api/candidates/top
├── dto/
│   ├── ApiResponse.java
│   ├── ApplicationRequest.java
│   ├── CandidateResponse.java
│   ├── MlResponse.java
│   └── RegisterRequest.java
├── entity/
│   ├── Application.java
│   ├── User.java
│   └── UserRole.java
├── exception/
│   ├── BinAlreadyExistsException.java
│   ├── GlobalExceptionHandler.java
│   └── MlServiceException.java
├── init/
│   └── DataInitializer.java      # Создаёт admin при первом старте
├── repository/
│   ├── ApplicationRepository.java
│   └── UserRepository.java
├── security/
│   └── CustomUserDetailsService.java
└── service/
    ├── ApplicationService.java
    ├── AuthService.java
    └── CandidateService.java
```
