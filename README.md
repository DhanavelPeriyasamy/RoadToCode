# RoadToCode

**Code. Compete. Improve.**

Online coding judge and competitive programming platform, created and maintained by [Dhanavel Periyasamy](https://github.com/DhanavelPeriyasamy).

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)

## Overview

I am building RoadToCode to bring algorithm practice, source-code submissions, timed contests and verified performance analytics into a unified developer workspace. The system separates the web application, business APIs, relational persistence and code evaluation infrastructure.

## Engineering capabilities

| Component | Implementation |
| --- | --- |
| Web application | React, TypeScript, Monaco Editor, responsive themes, dedicated application routes |
| Account management | Email/password registration and login, BCrypt password hashing, JWT access tokens, rotating refresh tokens, profile editing |
| Access control | Spring Security, administrator role enforcement and submission ownership checks |
| Problem library | PostgreSQL-backed challenges, public examples, protected test cases, bookmarks and administration |
| Submissions | Persistent, transactional evaluation queue, per-account and global queue limits, history and status retrieval |
| Contests | Scheduling, registration, deadline validation, contest submissions and server-side ranking queries |
| Analytics | Submission counts, distinct attempts, solved counts and acceptance rate derived from stored verdicts |
| Community | Authenticated discussion publishing |
| Infrastructure | Docker Compose, PostgreSQL, Flyway, CI workflows, health endpoints |

**Execution boundary:** The API queues work; it does not run submitted programs. The separate Java judge worker claims jobs using renewable leases, compiles and evaluates in isolated containers, and persists verdicts. It must be deployed on a dedicated hardened Linux host with gVisor. Without the worker, submissions remain queued. No fabricated results are displayed. Public execution requires TLS, staging tests and an independent security review.

## Architecture

```mermaid
flowchart TD
  Browser[React browser application] --> API[Spring Boot REST API]
  API --> Auth[Spring Security / JWT]
  API --> DB[(PostgreSQL)]
  DB --> Jobs[Durable judge jobs]
  Jobs --> Worker[Isolated judge service]
  Worker --> DB
```

The persistence layer uses Spring JDBC for explicit parameterized SQL and transactional queue and scoring operations. Flyway owns schema evolution. Java records define typed API contracts. The frontend consumes server APIs and retains code drafts on the device. Dedicated account pages and role-protected administration support problem publishing, editing, private test cases and contest scheduling. The public library is served by PostgreSQL, not bundled data.

## Judge engine

Java 21, Python 3.12, C++20 and Node.js 22 are supported by separate execution images. Compilation is isolated; each test runs in a new network-disabled container. See [deployment instructions](docs/DEPLOYMENT.md#dedicated-judge-host) and [execution security](docs/SECURITY.md). The production worker must be hosted separately from Render and Vercel. Current deployment status must be verified on the actual hosts.

## Getting started

Requirements: Git, Docker Engine/Desktop and Docker Compose. For individual module development, install Java 21, Maven and Node.js 22.

```bash
git clone https://github.com/DhanavelPeriyasamy/RoadToCode.git
cd RoadToCode
```

Copy `.env.example` to `.env` (Windows PowerShell: `Copy-Item .env.example .env`). Set a strong PostgreSQL password and a cryptographically random JWT secret of at least 32 bytes. Never commit the values. Optional `ADMIN_EMAIL`, `ADMIN_USERNAME` and `ADMIN_PASSWORD` provision an administrator at startup; all three must be set together. Use a unique password of at least 12 characters. Remove bootstrap credentials from the deployment environment after provisioning.

```bash
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend health: http://localhost:8080/actuator/health
- PostgreSQL: private Compose network.

The frontend container proxies `/api` to the backend. The Vite development server also proxies local API requests to port 8080. For a separately hosted frontend, set `VITE_API_URL` to the backend HTTPS origin (without a trailing /api), and configure `CORS_ORIGINS` on the backend to the exact frontend origin.

## Repository structure

```text
RoadToCode/
├── frontend/            React application, components, pages, API client, tests
├── backend/             Spring Boot API
│   ├── src/main/java/com/codearena/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   ├── security/
│   │   ├── config/
│   │   └── exception/
│   ├── src/main/resources/db/migration/
│   └── src/test/
├── judge-service/       Independent Java judge worker
├── execution-images/    Language runtime images
├── infrastructure/      Infrastructure configuration
├── docs/                Engineering documentation
├── .github/workflows/    Continuous integration
├── docker-compose.yml
└── README.md
```

## Quality and security

Run frontend checks with `npm install`, `npm test` and `npm run build` inside `frontend`. Run backend checks with `mvn verify` inside `backend` using an isolated PostgreSQL database and the required environment variables. GitHub Actions configures PostgreSQL for integration tests. Check workflow results before releasing.

Secrets remain outside version control. Account passwords use BCrypt; JWT access tokens expire after 15 minutes and refresh tokens rotate with a seven-day lifetime. The frontend stores the current session in browser session storage. Production security work includes hardened token handling, ingress rate limits, abuse controls, dependency patching, monitoring, backup and recovery, and isolation of worker credentials and execution environments. Public arbitrary code execution is not enabled by the web API.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [API contracts](docs/API.md)
- [Database](docs/DATABASE.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Security](docs/SECURITY.md)
- [Engineering milestones](docs/ROADMAP.md)
- [Contributing](CONTRIBUTING.md)

## Author

**Dhanavel Periyasamy** · [GitHub](https://github.com/DhanavelPeriyasamy) · [LinkedIn](https://www.linkedin.com/in/dhanavelperiyasamy/)

RoadToCode is my software engineering portfolio project, combining full-stack development, algorithmic problem-solving, security, concurrency and reliable system design.

## License

See [LICENSE](LICENSE). Licensing terms have not been selected.

---

**RoadToCode — A journey from writing code to building reliable software.**
