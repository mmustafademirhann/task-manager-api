# Task Manager API

A REST API for managing personal tasks, built with Spring Boot 3
and secured with **JWT authentication**. Every user only sees and
manages their own tasks.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![License](https://img.shields.io/badge/License-MIT-blue)

## Features

- **Register / login** with BCrypt password hashing
- **Stateless JWT auth** (HS256, configurable secret and TTL)
- Task CRUD with **per-user ownership isolation** — accessing
  another user's task returns `404`, never leaking existence
- Filter tasks by status, with pagination and sorting
- Status (`TODO`, `IN_PROGRESS`, `DONE`) and priority
  (`LOW`, `MEDIUM`, `HIGH`) enums
- Consistent error responses with field-level validation details
- Interactive API docs via Swagger UI

## Tech Stack

| Layer      | Technology                                |
|------------|-------------------------------------------|
| Language   | Java 17                                   |
| Framework  | Spring Boot 3.3 (Web, Data JPA, Security) |
| Auth       | JWT via jjwt 0.12                         |
| Database   | H2 (in-memory, zero setup)                |
| Docs       | springdoc-openapi / Swagger UI            |
| Build      | Maven                                     |
| Testing    | JUnit 5, Mockito, AssertJ                 |

## Getting Started

### Prerequisites

- JDK 17+
- Maven 3.9+

### Run

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 console: `http://localhost:8080/h2-console`
  (JDBC URL: `jdbc:h2:mem:taskmanager`, user: `sa`)

The bundled JWT secret is for local development only. Override it
in production:

```bash
export JWT_SECRET=$(openssl rand -base64 48)
```

### Run Tests

```bash
mvn test
```

## API Reference

### Auth (public)

| Method | Endpoint                | Description        |
|--------|-------------------------|--------------------|
| POST   | `/api/v1/auth/register` | Create an account  |
| POST   | `/api/v1/auth/login`    | Get a JWT          |

### Tasks (require `Authorization: Bearer <token>`)

| Method | Endpoint             | Description                  |
|--------|----------------------|------------------------------|
| GET    | `/api/v1/tasks`      | List own tasks (paginated)   |
| GET    | `/api/v1/tasks/{id}` | Get one task                 |
| POST   | `/api/v1/tasks`      | Create a task                |
| PUT    | `/api/v1/tasks/{id}` | Update a task                |
| DELETE | `/api/v1/tasks/{id}` | Delete a task                |

### Example flow

```bash
# 1. Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
        "name": "Jane Doe",
        "email": "jane@example.com",
        "password": "s3cret-pass"
      }'

# 2. Grab the token from the response, then create a task
TOKEN="<paste token here>"

curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
        "title": "Prepare portfolio",
        "description": "Polish README files",
        "status": "TODO",
        "priority": "HIGH",
        "dueDate": "2026-08-01"
      }'

# 3. List tasks filtered by status
curl "http://localhost:8080/api/v1/tasks?status=TODO" \
  -H "Authorization: Bearer $TOKEN"
```

### Error Responses

| Status | Case                                  |
|--------|---------------------------------------|
| 400    | Validation errors / malformed body    |
| 401    | Missing/invalid token, bad login      |
| 404    | Task not found (or not yours)         |
| 409    | Email already registered              |

## Project Structure

```
src/main/java/.../taskmanager
├── controller    # auth + task endpoints
├── service       # business logic
├── security      # JWT service, auth filter, security config
├── repository    # Spring Data JPA
├── model         # JPA entities and enums
├── dto           # request/response records
└── exception     # custom exceptions + handler
```

## License

[MIT](LICENSE)
