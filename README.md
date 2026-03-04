# DemoPrj — Microservices Demo

A demo microservices project built with **Spring Boot 4**, **Spring Cloud Gateway** and **PostgreSQL**, containerised with **Docker Compose**.

```
Client (Browser)
    │  port 3000
    ▼
Frontend (Nginx — static HTML/JS/CSS)
    │
    │  port 8080
    ▼
API Gateway  ──[JWT validation]──►  UserService   (port 8081)
                                 └─►  OrderService (port 8082)

UserService  ──[Feign + Circuit Breaker]──►  OrderService
UserService  ──►  PostgreSQL  (port 5432)
OrderService ──►  PostgreSQL  (port 5433)
```

---

## Services

| Service | Port | Description |
|---|---|---|
| API Gateway | `8080` | Single entry point, JWT auth filter, routing |
| UserService | `8081` | User management, auth (login/register), JWT generation |
| OrderService | `8082` | Order management |
| Frontend | `3000` | Static UI served by Nginx |
| UserService DB | `5432` | PostgreSQL for UserService |
| OrderService DB | `5433` | PostgreSQL for OrderService |

---

## Prerequisites

| Tool | Minimum version | Notes |
|---|---|---|
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | 4.x | Includes Docker Compose v2 |
| Java JDK | 21 | Only needed for local development without Docker |

> **Windows users:** Make sure Docker Desktop is running before executing any `docker compose` commands.

---

## Quick Start (Docker Compose — recommended)

```bash
# Clone the repo
git clone <repo-url>
cd DemoPrj

cp .env.example .env

docker compose up --build

# Or run in detached mode
docker compose up --build -d
```

Wait for all containers to become healthy (takes ~60 s on first run while images are built and databases initialise).

Open the frontend: **http://localhost:3000**

### Useful Compose commands

```bash
# View logs for all services
docker compose logs -f

# View logs for a specific service
docker compose logs -f user-service

# Stop all services (keeps volumes / DB data)
docker compose down

# Stop and wipe all volumes (fresh DB)
docker compose down -v

# Rebuild a single service after code change
docker compose up --build user-service
```

---

## Running Locally (without Docker)

You still need two running PostgreSQL instances, or you can start only the databases with Compose:

```bash
docker compose up -d userservice-postgres orderservice-postgres
```

Then run each service from its own directory:

```bash
# UserService
cd UserService_DemoPrj
./gradlew bootRun

# OrderService (new terminal)
cd OrderService_DemoPrj
./gradlew bootRun

# API Gateway (new terminal)
cd APIgateway_DemoPrj
./gradlew bootRun
```

Open the frontend directly in the browser: `frontend/index.html`

> On Windows use `gradlew.bat` instead of `./gradlew`.

### Environment Variables (local override)

Each service reads its config from `application.yaml` with env-var fallbacks. You only need to set these if your local PostgreSQL uses different credentials:

| Variable | Default | Used by |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/userservice_db` | UserService |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5433/orderservice_db` | OrderService |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | UserService, OrderService |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | UserService, OrderService |
| `JWT_SECRET` | *(see below)* | UserService, Gateway |
| `USER_SERVICE_URL` | `http://localhost:8081` | Gateway, OrderService |
| `ORDER_SERVICE_URL` | `http://localhost:8082` | Gateway, UserService |

---

## JWT Secret

The JWT secret is shared between **UserService** (signs the token) and **API Gateway** (validates the token). There is **no default value** — `JWT_SECRET` must always be set explicitly.

**Docker Compose** — set it in the `.env` file (copied from `.env.example`):
```bash
cp .env.example .env
# Edit .env:
JWT_SECRET=your-strong-random-secret-here
```
Generate a secure value with: `openssl rand -hex 32`

**Local development (without Docker)** — set the env var in your shell before `bootRun`:
```bash
# Bash / Git Bash
export JWT_SECRET=your-strong-random-secret-here

# PowerShell
$env:JWT_SECRET="your-strong-random-secret-here"
```

> Both `user-service` and `api-gateway` must use the **same** secret value, otherwise JWT validation will fail with 401.

---

## API Overview

All requests go through the Gateway at `http://localhost:8080`.

| Path | Auth required | Upstream service |
|---|---|---|
| `POST /auth/login` | No | UserService |
| `POST /auth/register` | No | UserService |
| `GET /users/**` | Yes (JWT) | UserService |
| `ANY /orders/**` | Yes (JWT) | OrderService |
| `GET /actuator/**` | No | UserService (health/CB status) |

Send the JWT as a `Bearer` token in the `Authorization` header:

```
Authorization: Bearer <token>
```

---

## Tech Stack

- **Java 21**
- **Spring Boot 4.0.3**
- **Spring Cloud Gateway (WebFlux)** — API Gateway
- **Spring Cloud OpenFeign + OkHttp** — inter-service calls
- **Resilience4j** — Circuit Breaker on UserService → OrderService calls
- **Spring Security + JJWT 0.12.6** — JWT authentication
- **Spring Data JPA + PostgreSQL** — persistence
- **Lombok** — boilerplate reduction
- **Docker Compose** — local orchestration
- **Nginx** — frontend static file server
