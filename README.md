# ticketservice

Сервис поддержки пользователей, где клиенты создают обращения (тикеты), отслеживают их статус, общаются через комментарии, а система ведёт историю изменений и отправляет уведомления участникам процесса.

## Стек

- Java 25
- Spring Boot
- Spring Security + JWT
- PostgreSQL
- Flyway
- Docker

## Переменные окружения

Конфигурация в `.env`. Пример:

```env
FLYWAY_URL=
POSTGRES_URL=
POSTGRES_DB=
POSTGRES_USER=
POSTGRES_PASSWORD=
JWT_SECRET=
HTTP_TIMEOUT_CONNECTION=
HTTP_TIMEOUT_KEEP_ALIVE=
HTTP_SHUTDOWN_TIMEOUT=
HTTP_TIMEOUT_REQUEST=
```

## Запуск

Подготовить окружение, заполнить .env:

```bash
cp .env.example .env
```

Запустить докер:

```bash
docker compose up
```

Миграции применятся автоматически.

Запустить приложение:

```bash
./gradlew test
./gradlew bootRun
```

## Примеры curl

API доступен по адресу `http://localhost:8080`

### Регистрация 

```bash
curl -X POST "http://localhost:8080/auth/register?email=user@test.com&password=12345678&role=USER"
```

### Вход 

```bash
TOKEN=$(curl -s -X POST "http://localhost:8080/auth/login?email=user@test.com&password=12345678" | jq -r '.accessToken')
```

### Tickets

#### Создание тикета

```bash
curl -X POST "http://localhost:8080/tickets" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Ошибка в системе",
    "description": "Не работает авторизация",
    "priority": "HIGH",
    "authorId": "<UUID>"
  }'
```

#### Получение тикета

```bash
curl -X GET "http://localhost:8080/tickets/<TICKET_ID>" \
  -H "Authorization: Bearer $TOKEN"
```

#### Поиск тикетов

```bash
curl -X GET "http://localhost:8080/tickets?status=NEW&priority=HIGH" \
  -H "Authorization: Bearer $TOKEN"
```

С фильтрами:

- status
- priority
- authorId
- assigneeId
- fromDate
- toDate

#### Изменение статуса

```bash
curl -X PATCH "http://localhost:8080/tickets/<TICKET_ID>/status" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "IN_PROGRESS"
  }'
```

#### Назначение исполнителя

```bash
curl -X PATCH "http://localhost:8080/tickets/<TICKET_ID>/assign" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "assigneeId": "<UUID>"
  }'
```

### Comments

#### Добавить комментарий

```bash
curl -X POST "http://localhost:8080/tickets/<TICKET_ID>/comments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "authorId": "<UUID>",
    "text": "Нужно срочно исправить"
  }'
```

#### Получить комментарии

```bash
curl -X GET "http://localhost:8080/tickets/<TICKET_ID>/comments" \
  -H "Authorization: Bearer $TOKEN"
```

### History

#### История тикета

```bash
curl -X GET "http://localhost:8080/tickets/<TICKET_ID>/history" \
  -H "Authorization: Bearer $TOKEN"
```

### Users (только ADMIN)

#### Список пользователей

```bash
curl -X GET "http://localhost:8080/users?limit=20&offset=0" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

#### Блокировка

```bash
curl -X POST "http://localhost:8080/users/<USER_ID>/block" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

#### Разблокировка

```bash
curl -X POST "http://localhost:8080/users/<USER_ID>/unblock" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## OpenAPI

Описание API: `openapi.yaml`

Swagger после запуска доступен по адресу `http://localhost:8080/swagger-ui/index.html#/`
