# 🚀 MultiTool Backend - Инструкции по запуску и установке

## Предварительные требования

### 1. PostgreSQL
- **Linux**: `sudo apt-get install postgresql postgresql-contrib`
- **macOS**: `brew install postgresql`
- **Windows**: Скачай с https://www.postgresql.org/download/windows/

Проверка:
```bash
psql --version
```

### 2. Java 25+
```bash
java -version
# должно вывести Java 25 или выше
```

### 3. Maven 3.8+
```bash
mvn --version
```

---

## 🔧 Инструкции по установке

### Шаг 1: Создание базы данных

```bash
# Подключиться к PostgreSQL
psql -U postgres

# В psql выполнить:
CREATE DATABASE multitool;
CREATE USER multitool_user WITH PASSWORD 'yourpassword';
ALTER ROLE multitool_user SET client_encoding TO 'utf8';
ALTER ROLE multitool_user SET default_transaction_isolation TO 'read committed';
ALTER ROLE multitool_user SET default_transaction_deferrable TO on;
ALTER ROLE multitool_user SET default_transaction_deferrable TO on;
GRANT ALL PRIVILEGES ON DATABASE multitool TO multitool_user;

# Выход из psql
\q
```

**Или на Linux/macOS:**
```bash
sudo -u postgres createdb multitool
sudo -u postgres createuser -P multitool_user
# Введи пароль: yourpassword
```

### Шаг 2: Конфигурация приложения

Отредактировать файл `src/main/resources/application.properties`:

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/multitool
spring.datasource.username=multitool_user
spring.datasource.password=yourpassword

# JWT Secret (для production - сгенерируй длинный случайный ключ)
app.jwt.secret=mySecretKeyForJwtTokenGenerationAndValidationMultitoolBackend2025

# Директория для загрузки JAR файлов
app.upload.dir=/var/lib/multitool/extensions
```

### Шаг 3: Создание директории для загрузок

```bash
# Linux/macOS
sudo mkdir -p /var/lib/multitool/extensions
sudo chmod 755 /var/lib/multitool/extensions
sudo chown $USER:$USER /var/lib/multitool/extensions

# Windows (cmd с правами администратора)
mkdir C:\multitool\extensions
```

### Шаг 4: Компиляция и запуск

```bash
# Компилировать проект
mvn clean package

# Запустить сервер (выберите один способ):

# Способ 1: Через Maven
mvn spring-boot:run

# Способ 2: Напрямую через JAR
java -jar target/multitool-backend-1.1-SNAPSHOT.jar

# Способ 3: С кастомным портом
java -jar target/multitool-backend-1.1-SNAPSHOT.jar --server.port=9090
```

**Ожидаемый вывод:**
```
...
Tomcat started on port(s): 8080 (http) with context path ''
Started MultitoolApplication in 5.234 seconds
```

✅ **Сервер запущен на http://localhost:8080**

---

## 📡 Проверка API

### Проверить, что сервер запущен

```bash
curl -X GET http://localhost:8080/api/v1/categories
```

Ожидаемый ответ:
```json
{
  "data": [
    {"id": 1, "name": "utilities"},
    {"id": 2, "name": "productivity"},
    {"id": 3, "name": "entertainment"},
    {"id": 4, "name": "weather"},
    {"id": 5, "name": "health"},
    {"id": 6, "name": "social"}
  ]
}
```

### Регистрация пользователя

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

Ожидаемый ответ (201):
```json
{
  "id": 2,
  "username": "testuser",
  "email": "test@example.com",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenExpiresAt": "2026-05-09T10:30:00"
}
```

---

## 📋 Полезные команды

### Просмотр логов базы данных

```bash
# Linux/macOS
tail -f /var/log/postgresql/postgresql.log

# macOS (Homebrew)
tail -f /usr/local/var/log/postgres.log
```

### Проверка подключения к БД

```bash
psql -U multitool_user -d multitool -h localhost

# В psql:
\dt           # Список таблиц
\d users      # Описание таблицы users
SELECT * FROM users;  # Выборка пользователей
\q            # Выход
```

### Очистка кэша Maven

```bash
mvn clean
```

### Пересборка всего проекта

```bash
mvn clean install
```

### Запуск тестов

```bash
mvn test
```

---

## 🐛 Решение проблем

### Ошибка: "Connection refused"
- ✅ Проверить, запущен ли PostgreSQL: `pg_isready -h localhost`
- ✅ Проверить credentials в `application.properties`
- ✅ Убедиться, что БД существует: `psql -U postgres -l`

### Ошибка: "java.lang.UnsupportedClassVersionError"
- ✅ Проверить версию Java: `java -version`
- ✅ Убедиться, что используется Java 25+

### Ошибка: "Permission denied" для /var/lib/multitool/extensions
- ✅ На Linux: `sudo chown $USER:$USER /var/lib/multitool/extensions`
- ✅ Проверить права: `ls -la /var/lib/multitool/`

### Таблицы не создаются
- ✅ Проверить логи: `tail -f logs/spring.log`
- ✅ Убедиться, что `spring.jpa.hibernate.ddl-auto=update` установлен
- ✅ Проверить БД вручную: `psql -U multitool_user -d multitool`

### CORS ошибки при запросах с клиента
- ✅ Убедиться, что origin настроен в `SecurityConfig.java`:
  ```java
  configuration.setAllowedOrigins(Arrays.asList("http://localhost:5000", "http://localhost:8080"));
  ```

---

## 📚 Дополнительные ресурсы

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **PostgreSQL Docs**: https://www.postgresql.org/docs/
- **JWT (JJWT)**: https://github.com/jwtk/jjwt
- **Spring Security**: https://spring.io/projects/spring-security

---

## 🔐 Production Checklist

Перед развертыванием на production:

- [ ] Изменить `app.jwt.secret` на длинный случайный ключ (256+ бит)
- [ ] Установить `spring.jpa.hibernate.ddl-auto=validate` (не update)
- [ ] Включить HTTPS (SSL/TLS сертификат)
- [ ] Настроить правильные CORS origins
- [ ] Увеличить JWT expiration для более длительных сессий
- [ ] Настроить логирование на INFO (не DEBUG)
- [ ] Добавить мониторинг и alerting
- [ ] Регулярные резервные копии БД
- [ ] Использовать переменные окружения для sensitive данных

Пример использования env переменных:

```bash
export DB_URL=jdbc:postgresql://prod-db.example.com:5432/multitool
export DB_USER=multitool_user
export DB_PASSWORD=securepassword123
export JWT_SECRET=verylongrandomsecretkey256bits...
export UPLOAD_DIR=/mnt/extensions

java -jar target/multitool-backend-1.1-SNAPSHOT.jar \
  --spring.datasource.url=$DB_URL \
  --spring.datasource.username=$DB_USER \
  --spring.datasource.password=$DB_PASSWORD \
  --app.jwt.secret=$JWT_SECRET \
  --app.upload.dir=$UPLOAD_DIR
```

---

## 💡 Быстрые советы

1. **Для локальной разработки** можно использовать Docker Compose для PostgreSQL:
   ```bash
   docker run -d -e POSTGRES_PASSWORD=password -p 5432:5432 postgres:15
   ```

2. **Использовать Postman** для тестирования API (скачай collection из примеров)

3. **Hot reload** во время разработки:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.arguments="--spring.devtools.restart.enabled=true"
   ```

4. **Генерация случайного JWT secret**:
   ```bash
   openssl rand -base64 32
   ```

---

Успехов в разработке! 🎉

