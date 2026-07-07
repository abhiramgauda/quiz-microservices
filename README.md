# Quiz Microservices

A quiz application built with a Spring Boot microservices architecture — service discovery, an API gateway, and inter-service communication via Feign clients.

## Architecture

```
                        ┌─────────────────┐
                        │ Service Registry │
                        │   (Eureka)       │
                        │   :8761          │
                        └────────▲────────┘
                                 │ register/discover
              ┌──────────────────┼──────────────────┐
              │                  │                  │
      ┌───────▼──────┐   ┌───────▼───────┐  ┌───────▼───────┐
      │ API Gateway  │   │ Question       │  │ Quiz          │
      │   :8765      │──▶│ Service        │◀─│ Service       │
      │              │   │ :8081          │  │ :8082         │
      └──────────────┘   └───────┬────────┘  └───────┬───────┘
                                  │                   │
                          ┌───────▼────────┐  ┌───────▼────────┐
                          │  MySQL         │  │  MySQL         │
                          │  questiondb    │  │  quizdb        │
                          └────────────────┘  └────────────────┘
```

- **Service Registry** — Eureka server for service discovery.
- **API Gateway** — Spring Cloud Gateway, routes requests to services via discovery-locator (no manual route config needed).
- **Question Service** — Owns the question bank (CRUD, category filtering, random question selection, scoring).
- **Quiz Service** — Creates quizzes and orchestrates calls to Question Service via Feign (OpenFeign) for question generation and scoring.

## Tech stack

- Java 21, Spring Boot
- Spring Cloud Netflix Eureka (service discovery)
- Spring Cloud Gateway (API gateway)
- Spring Cloud OpenFeign (inter-service HTTP calls)
- Spring Data JPA + MySQL
- Docker & Docker Compose

## Running locally

**Requirements:** Docker Desktop (or Docker Engine + Compose plugin).

1. Create a `.env` file in the project root:
   ```
   DB_ROOT_PASSWORD=your_password_here
   ```
2. Build and start everything:
   ```bash
   docker compose up --build
   ```
3. Check service registration: open `http://localhost:8761` — you should see `QUESTIONSERVICE`, `QUIZMICRO`, and `API-GATEWAY` registered.

## API Reference

### Question Service (`:8081`)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/question/allQuestions` | List all questions |
| GET | `/question/category/{category}` | List questions by category |
| POST | `/question/add` | Add a new question |
| GET | `/question/generate?category=&numQuestion=` | Get random question IDs for a category |
| POST | `/question/getQuestions` | Get question details (without answers) for a list of IDs |
| POST | `/question/getScore` | Score a list of submitted responses |

### Quiz Service (`:8082`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/quiz/create` | Create a quiz for a category (fetches question IDs from Question Service) |
| GET | `/quiz/get/{id}` | Get the questions for a quiz |
| POST | `/quiz/submit/{id}` | Submit responses and get a score |

### Via API Gateway (`:8765`)

Routes are resolved automatically by service ID (discovery-locator), e.g.:
```
http://localhost:8765/questionservice/question/allQuestions
http://localhost:8765/quizmicro/quiz/get/1
```

## Example usage

Add a question:
```bash
curl -X POST http://localhost:8081/question/add \
  -H "Content-Type: application/json" \
  -d '{"questionTitle":"Capital of France?","option1":"Paris","option2":"London","option3":"Rome","option4":"Berlin","rightAnswer":"Paris","difficultylevel":"easy","category":"geography"}'
```

Create a quiz:
```bash
curl -X POST http://localhost:8082/quiz/create \
  -H "Content-Type: application/json" \
  -d '{"category":"geography","numQ":1,"title":"Geo Quiz"}'
```

## Notes

- Each service manages its own database (`questiondb`, `quizdb`) — database-per-service pattern.
- Credentials are externalized via `.env` (not committed) and read by Docker Compose at runtime.
