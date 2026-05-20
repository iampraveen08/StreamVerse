# StreamVerse

A lightweight OTT content management backend with JWT auth, MySQL + MongoDB dual persistence, Redis cache, and Kafka event-driven view tracking.

## What is implemented

- Spring Boot 3 backend with Java 17
- JWT authentication with `ROLE_ADMIN` / `ROLE_VIEWER`
- MySQL for relational content and user data
- MongoDB for dynamic content metadata
- Redis caching on `GET /content` and `GET /content/{id}`
- Kafka event publishing on content view and asynchronous view count updates
- Simple admin UI served from Spring Boot static resources
- OpenAPI documentation available at `/swagger-ui.html`
- Docker Compose setup for app, MySQL, MongoDB, Redis, Zookeeper, and Kafka

## Local setup

1. Copy environment example:

```bash
cp .env.example .env
```

2. Start services:

```bash
docker compose up --build
```

3. Open the UI:

- `http://localhost:8080`
- API docs at `http://localhost:8080/swagger-ui.html`

## API Endpoints

- `POST /auth/register`
- `POST /auth/login`
- `GET /content`
- `GET /content/{id}`
- `GET /content/{id}/stream-url`
- `POST /content` (admin only)
- `PUT /content/{id}` (admin only)
- `DELETE /content/{id}` (admin only)

## Notes

- Content metadata like subtitles, custom fields, and regional availability is stored in MongoDB.
- The application returns a standard response envelope:
  `{ "success": boolean, "data": ..., "error": ... }`
- Use the admin dashboard to create and manage content after login.

## Known limitations

- Refresh token rotation is not implemented.
- Full-text search is provided through SQL `LIKE` search across title, description, and tags.
- Kafka configuration is local-only and designed for development / evaluation.
