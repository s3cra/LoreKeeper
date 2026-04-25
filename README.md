# LoreKeeper Backend

Ktor backend with PostgreSQL + Exposed.

## Stack

- Kotlin
- Ktor (Netty)
- kotlinx.serialization
- PostgreSQL
- Exposed
- HikariCP

## Run

1. Start PostgreSQL (example with Docker):

```powershell
docker run --name lorekeeper-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=lorekeeper -p 5432:5432 -d postgres:16
```

2. (Optional) override DB settings:

```powershell
$env:DB_JDBC_URL="jdbc:postgresql://localhost:5432/lorekeeper"
$env:DB_USER="postgres"
$env:DB_PASSWORD="postgres"
```

3. Start backend:

```powershell
cd C:\Users\nirom\Desktop\tz_mobile_app\backend
.\gradlew.bat run
```

Server URL: `http://localhost:8080`

## Architecture

- `config` - app/database config loading
- `db` - DataSource init and Exposed table schema
- `domain` - models and repository contracts
- `data/repository` - Exposed repository implementations
- `service` - business logic
- `web` - DTO and Ktor routing

## Demo account

Create via `POST /auth/register` (no hardcoded in-memory seed now).

## API

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/reset`
- `GET /universes`
- `POST /universes`
- `GET /universes/{id}/items?type=EVENT&tag=war`
- `POST /universes/{id}/items`
- `GET /universes/{id}/timeline`
- `DELETE /items/{id}`

All routes except `/auth/*` require header:

`Authorization: Bearer <token>`

## Notes

- Tables are auto-created at startup.
- Password reset is mock (response only).
