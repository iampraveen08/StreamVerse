# StreamVerse

StreamVerse is an OTT backend service built with Spring Boot, designed to manage streaming content, user authentication, caching, and event-driven view tracking.

## Project overview

This project is implemented as a Java Spring Boot application with the following architecture:

- Java 17 + Spring Boot 3.2
- Spring Web for REST APIs
- Spring Security with JWT authentication
- Spring Data JPA + MySQL for relational persistence
- Spring Data MongoDB for flexible content metadata
- Spring Cache + Redis for caching list and detail responses
- Apache Kafka for asynchronous event messaging
- Docker Compose for local development environment orchestration
- SpringDoc OpenAPI for generated API documentation
- A standard response envelope for all API responses

## Technology stack

- Java 17
- Spring Boot 3.2.x
- Spring Security
- Spring Data JPA, Spring Data MongoDB
- Redis (Lettuce client)
- Kafka / Zookeeper
- MySQL 8.0
- MongoDB 6.0
- Docker, Docker Compose
- JWT token authentication
- BCrypt password hashing

## Runtime and environment

The application reads runtime configuration from environment variables and `application.yml`.

Key environment variables:

- `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`
- `MONGO_URI`
- `REDIS_HOST`, `REDIS_PORT`
- `JWT_SECRET`
- `KAFKA_BOOTSTRAP_SERVERS`
- `SPRING_PROFILES_ACTIVE`

The project also supports explicit Spring Boot environment properties if set:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_DATA_MONGODB_URI`
- `SPRING_REDIS_URL`
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`

## Docker Compose services

The repository includes a `docker-compose.yml` setup with the following services:

- `app` — Spring Boot backend service exposed on port `8080`
- `mysql` — MySQL 8.0 database, mapped to host port `3307`
- `mongo` — MongoDB 6.0 database, mapped to `27017`
- `redis` — Redis 7.0 cache server, mapped to `6379`
- `zookeeper` — ZooKeeper for Kafka coordination, mapped to `2181`
- `kafka` — Kafka broker, mapped to `9092`

Each service includes a basic healthcheck so Docker Compose can monitor readiness.

## Local setup

1. Copy the example environment file:

```bash
cp .env.example .env
```

2. Build and start the full stack:

```bash
docker compose up --build
```

3. Confirm the backend is available:

- `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health endpoint: `http://localhost:8080/actuator/health`

## Authentication and security

All non-auth endpoints require a valid JWT bearer token in the request header:

```http
Authorization: Bearer <token>
```

The application supports two roles:

- `ROLE_ADMIN` — can create, update, and delete content
- `ROLE_VIEWER` — can browse content and generate stream URLs

The `/auth/register` endpoint accepts only valid `role` values: `ROLE_ADMIN` or `ROLE_VIEWER`.

## API endpoints

### 1. Register user

`POST /auth/register`

Request body:

```json
{
  "username": "adminuser",
  "password": "StrongPassword123",
  "role": "ROLE_ADMIN"
}
```

Response body:

```json
{
  "success": true,
  "data": {
    "token": "<jwt-token>"
  },
  "error": null
}
```

### 2. Login user

`POST /auth/login`

Request body:

```json
{
  "username": "adminuser",
  "password": "StrongPassword123"
}
```

Response body:

```json
{
  "success": true,
  "data": {
    "token": "<jwt-token>"
  },
  "error": null
}
```

### 3. List content

`GET /content`

Query parameters:

- `search` — optional text search across title/description/tags
- `category` — optional content category
- `status` — optional status filter
- `type` — optional content type filter
- `page` — page number, default `0`
- `size` — page size, default `10`
- `sort` — sort expression, default `createdAt,desc`

Response body:

```json
{
  "success": true,
  "data": {
    "items": [
      {
        "id": "...",
        "title": "Sample Movie",
        "description": "...",
        "type": "movie",
        "category": "action",
        "tags": ["hd", "4k"],
        "status": "published",
        "viewCount": 42,
        "createdAt": "2026-05-21T00:00:00Z",
        "updatedAt": "2026-05-21T00:00:00Z",
        "subtitles": ["en", "es"],
        "customFields": {"rating": "PG-13"},
        "regionAvailability": {"US": true, "EU": false}
      }
    ],
    "page": 0,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1
  },
  "error": null
}
```

### 4. Get content by ID

`GET /content/{id}`

Response body:

```json
{
  "success": true,
  "data": {
    "id": "...",
    "title": "Sample Movie",
    "description": "...",
    "type": "movie",
    "category": "action",
    "tags": ["hd", "4k"],
    "status": "published",
    "viewCount": 42,
    "createdAt": "2026-05-21T00:00:00Z",
    "updatedAt": "2026-05-21T00:00:00Z",
    "subtitles": ["en", "es"],
    "customFields": {"rating": "PG-13"},
    "regionAvailability": {"US": true, "EU": false}
  },
  "error": null
}
```

### 5. Get stream URL

`GET /content/{id}/stream-url`

Response body:

```json
{
  "success": true,
  "data": {
    "streamUrl": "https://stream.example.com/play/abc123"
  },
  "error": null
}
```

### 6. Create content (admin only)

`POST /content`

Request body:

```json
{
  "title": "New Movie",
  "description": "A new release.",
  "type": "movie",
  "category": "drama",
  "status": "published",
  "tags": ["new", "featured"],
  "subtitles": ["en", "fr"],
  "customFields": {"director": "Jane Doe"},
  "regionAvailability": {"US": true, "EU": true}
}
```

Response body:

```json
{
  "success": true,
  "data": {
    "id": "...",
    "title": "New Movie",
    "description": "A new release.",
    "type": "movie",
    "category": "drama",
    "tags": ["new", "featured"],
    "status": "published",
    "viewCount": 0,
    "createdAt": "2026-05-21T00:00:00Z",
    "updatedAt": "2026-05-21T00:00:00Z",
    "subtitles": ["en", "fr"],
    "customFields": {"director": "Jane Doe"},
    "regionAvailability": {"US": true, "EU": true}
  },
  "error": null
}
```

### 7. Update content (admin only)

`PUT /content/{id}`

Request body is the same schema as create.

Response body:

```json
{
  "success": true,
  "data": {
    "id": "...",
    "title": "Updated Movie Title",
    "description": "Updated description.",
    "type": "movie",
    "category": "drama",
    "tags": ["updated"],
    "status": "published",
    "viewCount": 42,
    "createdAt": "...",
    "updatedAt": "...",
    "subtitles": ["en"],
    "customFields": {"director": "Jane Doe"},
    "regionAvailability": {"US": true}
  },
  "error": null
}
```

### 8. Delete content (admin only)

`DELETE /content/{id}`

Response body:

```json
{
  "success": true,
  "data": null,
  "error": null
}
```

## Data models

### RegisterRequest

- `username` — required
- `password` — required
- `role` — required, must be `ROLE_ADMIN` or `ROLE_VIEWER`

### AuthRequest

- `username` — required
- `password` — required

### ContentRequest

- `title` — required
- `description` — required
- `type` — required
- `category` — required
- `status` — required
- `tags` — optional list of strings
- `subtitles` — optional list of subtitle language codes
- `customFields` — optional map of additional metadata
- `regionAvailability` — optional map of region code to availability flag

### ContentResponse

Includes the content payload plus metadata:

- `id`
- `title`
- `description`
- `type`
- `category`
- `tags`
- `status`
- `viewCount`
- `createdAt`
- `updatedAt`
- `subtitles`
- `customFields`
- `regionAvailability`

## Health and diagnostics

The service exposes health details at:

```bash
GET /actuator/health
```

This includes database, MongoDB, Redis, and disk health status.

## Notes on implementation

- Security is stateless; requests use JWT bearer tokens.
- Passwords are hashed using BCrypt.
- Redis is configured as the application cache layer.
- Kafka is used for asynchronous messaging and tracking streaming events.
- The application disables Flyway migrations and uses Hibernate `ddl-auto: update` for schema management.

## Troubleshooting

- If a container fails to start, confirm Docker is running and ports `8080`, `3307`, `27017`, `6379`, `2181`, `9092` are free.
- If `JWT_SECRET` is not set, the default secret `ChangeMePlease` is used, which is insecure for production.
- Use `docker compose logs app` to inspect Spring Boot startup and database connectivity errors.

## Project setup

Prerequisites:

- Docker & Docker Compose (for full stack local development)
- Java 17 (for local development / building)
- Maven (for building locally if you do not use Docker)

Quick setup steps:

1. Copy environment example into `.env` and edit if needed:

```bash
cp .env.example .env
# edit .env to adjust DB passwords, ports, or other settings
```

2. Start the full development stack (recommended):

```bash
docker compose up --build
```

3. Build and run locally without Docker (optional):

```bash
# build jar
mvn -DskipTests package

# run the app
mvn spring-boot:run
```

4. Open the app and docs:

- App: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

## Folder structure

Top-level layout (important files and folders):

```
StreamVerse/
├─ .env.example         # example env vars for Docker Compose
├─ docker-compose.yml   # local development stack (app, mysql, mongo, redis, kafka)
├─ Dockerfile           # multi-stage build for app image
├─ pom.xml              # Maven project descriptor
├─ src/
│  ├─ main/
│  │  ├─ java/com/enveu/streamverse/   # application code
│  │  │  ├─ controller/                # REST controllers (AuthController, ContentController)
│  │  │  ├─ service/                   # service layer
│  │  │  ├─ dto/                       # request/response DTOs
│  │  │  ├─ config/                    # Security, Redis, Kafka configs
│  │  │  └─ security/                  # JWT provider and filters
│  │  └─ resources/
│  │     ├─ application.yml            # runtime configuration
│  │     └─ static/                    # optional admin UI files
│  └─ test/                            # unit / integration tests
└─ README.md
```

Notes:

- Controllers are under `src/main/java/com/enveu/streamverse/controller`.
- DTOs and request/response shapes live in `src/main/java/com/enveu/streamverse/dto`.
- Security config and filters are in `src/main/java/com/enveu/streamverse/config` and `.../security`.

## How to run the project (detailed)

Run the full stack with Docker Compose (recommended for local dev):

```bash
cp .env.example .env      # create env file and edit as needed
docker compose up --build # builds the app image and starts all services

# check logs
docker compose logs -f app

# stop
docker compose down
```

Build and run locally (no Docker):

```bash
# set environment variables (example uses MYSQL running remotely/local)
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/streamverse
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=password
export SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/streamverse
export SPRING_REDIS_URL=redis://localhost:6379

# build
mvn -DskipTests package

# run
mvn spring-boot:run
```

Running tests:

```bash
mvn test
```

Common troubleshooting tips:

- If Maven fails resolving dependencies while building inside Docker, run `mvn -X package` locally to see full debug output and confirm network access to Maven Central.
- The Docker build stage runs `mvn -DskipTests package`; if downloads fail, ensure your host has internet access and Maven Central is reachable from inside Docker.
- If you need to speed up rebuilds during development, consider using `docker compose up --build --no-deps app` to rebuild only the app image.

## Quick commands reference

```bash
# start stack
docker compose up --build

# rebuild only app image
docker compose build app

# view app logs
docker compose logs -f app

# run local maven build
mvn -DskipTests package

# run locally with spring-boot
mvn spring-boot:run
```

## Production considerations

This repository is primarily a developer/demo backend. For production use:

- set a strong `JWT_SECRET`
- enable HTTPS
- use managed database services or secure credentials
- remove default `ChangeMePlease` secret values
- consider refresh tokens and role-based session expiration
- enable Flyway or explicit database migrations
