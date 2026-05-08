# MultiTool Backend - Java REST API

Полнофункциональный REST API сервер для управления расширениями (плагинами) на Spring Boot 3.

## 🚀 Быстрый старт

### Требования
- Java 25+
- PostgreSQL 12+
- Maven 3.8+

### 1. Настройка БД PostgreSQL

```bash
# Создать БД
createdb multitool

# Подключиться и создать таблицы (Spring JPA сделает автоматически при первом запуске)
```

### 2. Настройка приложения

Отредактировать `src/main/resources/application.properties`:

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/multitool
spring.datasource.username=postgres
spring.datasource.password=yourpassword

# JWT Secret (измени на надёжный ключ для production)
app.jwt.secret=mySecretKeyForJwtTokenGenerationAndValidationMultitoolBackend2025

# Директория для загрузки расширений
app.upload.dir=/var/lib/multitool/extensions
```

### 3. Компиляция и запуск

```bash
# Компилировать
mvn clean package

# Запустить сервер
mvn spring-boot:run

# Или напрямую JAR
java -jar target/multitool-backend-1.0-SNAPSHOT.jar
```

Сервер запустится на `http://localhost:8080`

---

## 📚 API Документация

**Base URL:** `http://localhost:8080/api/v1`

### Аутентификация

#### Регистрация
```bash
POST /auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "securePassword123"
}

Ответ (201 Created):
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "token": "eyJhbGc...",
  "tokenExpiresAt": 1777000000000
}
```

#### Логин
```bash
POST /auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "securePassword123"
}

Ответ (200 OK):
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "token": "eyJhbGc...",
  "tokenExpiresAt": 1777000000000
}
```

#### Проверка токена
```bash
GET /auth/verify
Authorization: Bearer <token>

Ответ (200 OK):
{
  "valid": true,
  "userId": 1,
  "expiresAt": 1777000000000
}
```

### Расширения (Extensions)

#### Получить список расширений
```bash
GET /extensions?page=1&per_page=20&sort=rating&search=calculator

Ответ (200 OK):
{
  "data": [
    {
      "id": 1,
      "name": "Calculator",
      "shortDescription": "Advanced calculator",
      "detailedDescription": "# Calculator\n...",
      "authorId": 5,
      "authorName": "John Smith",
      "extensionPath": null,
      "categories": [{"id": 1, "name": "utilities"}],
      "currentVersion": "2.1.0",
      "downloads": 150,
      "rating": 4.8,
      "releasedAt": 1776500000000,
      "updatedAt": 1776900000000
    }
  ],
  "pagination": {
    "page": 1,
    "per_page": 20,
    "total": 150,
    "total_pages": 8
  }
}
```

#### Получить расширение по ID
```bash
GET /extensions/{id}

Ответ (200 OK):
{
  "id": 1,
  "name": "Calculator",
  "shortDescription": "Advanced calculator",
  "detailedDescription": "# Calculator\n...",
  "authorId": 5,
  "authorName": "John Smith",
  "extensionPath": null,
  "categories": [{"id": 1, "name": "utilities"}],
  "currentVersion": "2.1.0",
  "downloads": 150,
  "rating": 4.8,
  "releasedAt": 1776500000000,
  "updatedAt": 1776900000000
}
```

#### Создать новое расширение (требуется авторизация)
```bash
POST /extensions
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "My Extension",
  "shortDescription": "A simple extension",
  "detailedDescription": "# My Extension\n...",
  "categories": ["utilities", "productivity"]
}

Ответ (201 Created):
{
  "id": 100,
  "name": "My Extension",
  ...
}
```

### Версии расширений

#### Загрузить новую версию (требуется авторизация)
```bash
POST /extensions/{id}/versions
Authorization: Bearer <token>
Content-Type: multipart/form-data

Form Data:
  - version: "1.0.0"
  - releaseNotes: "Initial release"
  - jarFile: <binary file>

Ответ (201 Created):
{
  "id": 1,
  "extensionId": 100,
  "version": "1.0.0",
  "releaseNotes": "Initial release",
  "fileSize": 2048576,
  "sha256": "a1b2c3d4e5f6...",
  "downloadUrl": "/api/v1/extensions/100/download?version=1.0.0",
  "releasedAt": 1776900000000
}
```

#### Скачать расширение
```bash
GET /extensions/{id}/download?version=1.0.0

Ответ (200 OK):
Content-Type: application/octet-stream
Content-Disposition: attachment; filename="extension-1.0.0.jar"
X-File-SHA256: a1b2c3d4e5f6...

[Binary JAR content]
```

### Категории

#### Получить все категории
```bash
GET /categories

Ответ (200 OK):
{
  "data": [
    {"id": 1, "name": "utilities"},
    {"id": 2, "name": "productivity"},
    {"id": 3, "name": "entertainment"}
  ]
}
```

### Установленные расширения

#### Получить установленные расширения пользователя
```bash
GET /users/{userId}/installed-extensions
Authorization: Bearer <token>

Ответ (200 OK):
{
  "data": [
    {
      "id": 1,
      "extensionId": 5,
      "extensionName": "Calculator",
      "installedVersion": "2.0.5",
      "currentAvailableVersion": "2.1.0",
      "installedAt": 1776000000000,
      "isEnabled": true,
      "needsUpdate": true
    }
  ]
}
```

#### Установить расширение
```bash
POST /users/{userId}/installed-extensions
Authorization: Bearer <token>
Content-Type: application/json

{
  "extensionId": 5,
  "installedVersion": "2.1.0"
}

Ответ (201 Created):
{
  "id": 1,
  "extensionId": 5,
  "extensionName": "Calculator",
  "installedVersion": "2.1.0",
  "installedAt": 1776900000000,
  "isEnabled": true,
  "needsUpdate": false
}
```

#### Обновить установленное расширение
```bash
PATCH /users/{userId}/installed-extensions/{installedId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "isEnabled": false,
  "installedVersion": "2.1.0"
}

Ответ (200 OK):
{
  "id": 1,
  "extensionId": 5,
  ...
}
```

#### Удалить установленное расширение
```bash
DELETE /users/{userId}/installed-extensions/{installedId}
Authorization: Bearer <token>

Ответ (204 No Content):
```

### Рейтинги

#### Оставить рейтинг
```bash
POST /extensions/{extensionId}/ratings
Authorization: Bearer <token>
Content-Type: application/json

{
  "rating": 5,
  "review": "Great extension!"
}

Ответ (201 Created):
{
  "id": 1,
  "userId": 1,
  "extensionId": 5,
  "rating": 5,
  "review": "Great extension!",
  "createdAt": 1776900000000
}
```

#### Получить рейтинги расширения
```bash
GET /extensions/{extensionId}/ratings

Ответ (200 OK):
{
  "data": [
    {
      "id": 1,
      "userId": 1,
      "extensionId": 5,
      "rating": 5,
      "review": "Great extension!",
      "createdAt": 1776900000000
    }
  ]
}
```

---

## 🔒 Безопасность

- **JWT токены** используются для аутентификации (exp: 24 часа)
- **HTTPS** обязателен для production
- **CORS** настроен для локальной разработки (localhost:5000, localhost:8080)
- **CSRF защита** включена (отключена для API)
- **Пароли** хешированы с помощью BCrypt
- **SHA256** для проверки целостности JAR файлов

---

## 📁 Структура проекта

```
src/main/
├── java/org/stepan/multitool/
│   ├── MultitoolApplication.java          # Точка входа
│   ├── config/                            # Конфигурация
│   │   ├── AppConfig.java
│   │   ├── SecurityConfig.java
│   │   └── PasswordEncoderConfig.java
│   ├── controller/                        # REST контроллеры
│   │   ├── AuthController.java
│   │   ├── ExtensionController.java
│   │   ├── VersionController.java
│   │   ├── CategoryController.java
│   │   ├── InstalledExtensionController.java
│   │   └── RatingController.java
│   ├── exception/                         # Обработка ошибок
│   │   ├── ResourceNotFoundException.java
│   │   ├── ValidationException.java
│   │   └── GlobalExceptionHandler.java
│   ├── model/                             # Сущности и DTO
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── Extension.java
│   │   │   ├── ExtensionVersion.java
│   │   │   ├── Category.java
│   │   │   ├── InstalledExtension.java
│   │   │   └── Rating.java
│   │   └── dto/
│   │       ├── AuthRequestDto.java
│   │       ├── AuthResponseDto.java
│   │       ├── ExtensionDto.java
│   │       ├── ExtensionVersionDto.java
│   │       ├── CategoryDto.java
│   │       ├── InstalledExtensionDto.java
│   │       └── RatingDto.java
│   ├── repository/                        # Data Access Layer
│   │   ├── UserRepository.java
│   │   ├── ExtensionRepository.java
│   │   ├── ExtensionVersionRepository.java
│   │   ├── CategoryRepository.java
│   │   ├── InstalledExtensionRepository.java
│   │   └── RatingRepository.java
│   ├── security/                          # JWT и безопасность
│   │   ├── JwtTokenProvider.java
│   │   └── JwtAuthenticationFilter.java
│   └── service/                           # Бизнес-логика
│       ├── AuthService.java
│       ├── ExtensionService.java
│       ├── CategoryService.java
│       ├── InstalledExtensionService.java
│       ├── RatingService.java
│       └── FileStorageService.java
└── resources/
    └── application.properties              # Конфигурация приложения
```

---

## 🐛 Инициализация БД (первый запуск)

Spring JPA автоматически создаст все таблицы при первом запуске благодаря настройке:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Если нужна чистая инициализация с test data, используй скрипт (можно добавить позже):

```sql
-- data.sql в resources/
INSERT INTO categories (name) VALUES ('utilities'), ('productivity'), ('entertainment');
INSERT INTO users (username, email, password_hash, created_at) VALUES 
  ('admin', 'admin@example.com', '$2a$10$...', NOW());
```

---

## 🧪 Тестирование

### Пример: Регистрация и логин

```bash
# Регистрация
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'

# Ответ:
# {
#   "id": 1,
#   "username": "testuser",
#   "email": "test@example.com",
#   "token": "eyJhbGc...",
#   "tokenExpiresAt": 1777000000000
# }

# Проверка токена
curl -X GET http://localhost:8080/api/v1/auth/verify \
  -H "Authorization: Bearer eyJhbGc..."

# Ответ:
# {
#   "valid": true,
#   "userId": 1,
#   "expiresAt": 1777000000000
# }
```

### Пример: Загрузить расширение

```bash
curl -X POST http://localhost:8080/api/v1/extensions/1/versions \
  -H "Authorization: Bearer <token>" \
  -F "version=1.0.0" \
  -F "releaseNotes=Initial release" \
  -F "jarFile=@calculator.jar"
```

---

## 📝 Заметки для разработчика

1. **PostgreSQL**: Убедись, что БД запущена и доступна по адресу из `application.properties`
2. **JWT Secret**: В production используй длинный случайный ключ (минимум 256 бит)
3. **Upload Dir**: Убедись, что директория `/var/lib/multitool/extensions` существует и имеет права на запись
4. **CORS**: Отредактируй `SecurityConfig.java` если нужны другие origins
5. **Logging**: Изменить level на `WARN` для production в `application.properties`

---

## 🔄 Будущие улучшения

- [ ] Swagger/OpenAPI документация
- [ ] Unit и Integration тесты
- [ ] Docker контейнеризация
- [ ] Database миграции (Flyway/Liquibase)
- [ ] Кэширование (Redis)
- [ ] Webhook уведомления
- [ ] Rate limiting
- [ ] Расширенный поиск и фильтрация по категориям

---

Успехов в разработке! 🚀

