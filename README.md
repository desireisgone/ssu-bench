# SsuBench

REST API платформа. Сервис, где заказчики размещают задания, исполнители откликаются на них, а оплата выполненной работы производится виртуальными баллами.

## Стек

- Java 21
- Spring Boot 4
- Spring Data JPA
- PostgreSQL
- Liquibase
- Docker Compose
- JWT
- BCrypt

## Запуск с Docker

Запуск всей инфраструктуры (база + приложение):

```bash
docker-compose up --build
```

Остановка:

```bash
docker-compose down
```

Остановка с удалением томов:

```bash
docker-compose down -v
```

Сервис будет доступен на `http://localhost:8080`.

## Миграции
Миграции Liquibase применятся автоматически при старте приложения.

Скрипты миграций находятся в папке migrations

## Переменные окружения

Все переменные настраиваются в файле `.env`.

- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` — параметры подключения к Postgres

## Прочие команды

Запуск тестов:

```bash
./gradlew test
```

## Примеры curl

### Подготовка переменных

```bash
export BASE_URL=http://localhost:8080
export CONSUMER_NAME=consumer
export EXECUTOR_NAME=executor
export PASSWORD=password123
export TASK_COST=100
```

### Регистрация пользователей

```bash
export CONSUMER_TOKEN=$(curl -s -X POST "$BASE_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$CONSUMER_NAME\",\"password\":\"$PASSWORD\",\"role\":\"ROLE_CONSUMER\"}" | \
  jq -r '.accessToken')
  
export EXECUTOR_TOKEN=$(curl -s -X POST "$BASE_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$EXECUTOR_NAME\",\"password\":\"$PASSWORD\",\"role\":\"ROLE_EXECUTOR\"}" | \
  jq -r '.accessToken')
```

1. **Создание задачи (Заказчик):**
```bash
export TASK_ID=$(curl -s -X POST "$BASE_URL/tasks/create" \
  -H "Authorization: Bearer $CONSUMER_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"task1\",\"description\":\"description1\",\"pay\":$TASK_COST}" | \
  jq -r '.id')
```

2. **Отклик на задачу (Исполнитель):**
```bash
export BID_ID=$(curl -s -X POST "$BASE_URL/tasks/$TASK_ID/bid" \
  -H "Authorization: Bearer $EXECUTOR_TOKEN" | \
  jq -r '.id')
```

3. **Выбор исполнителя (Заказчик):**
```bash
curl -X POST "$BASE_URL/tasks/$TASK_ID/submit/$BID_ID" \
  -H "Authorization: Bearer $CONSUMER_TOKEN"
```

4. **Отметка о выполнении (Исполнитель):**
```bash
curl -X POST "$BASE_URL/tasks/$TASK_ID/review" \
  -H "Authorization: Bearer $EXECUTOR_TOKEN"
```

5. **Подтверждение выполнения и оплата (Заказчик):**
```bash
curl -X POST "$BASE_URL/tasks/$TASK_ID/complete/$BID_ID" \
  -H "Authorization: Bearer $CONSUMER_TOKEN"
```

## OpenAPI

Описание API находится в файле `openapi.yaml`.
