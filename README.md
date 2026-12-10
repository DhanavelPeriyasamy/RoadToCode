<div align="center">
  <img src="frontend/public/logo.svg" width="96" alt="RoadToCode logo" />
  <h1>RoadToCode</h1>
  <p><strong>Code. Compete. Improve.</strong></p>
  <p>A full-stack algorithm practice and competitive programming platform built by Dhanavel Periyasamy.</p>
  <a href="https://roadtocodebyds.vercel.app">Website</a> ·
  <a href="docs/ARCHITECTURE.md">Architecture</a> ·
  <a href="docs/API.md">API reference</a> ·
  <a href="docs/DEPLOYMENT.md">Deployment</a>
</div>

![Frontend CI](https://github.com/DhanavelPeriyasamy/road_to_code/actions/workflows/frontend-ci.yml/badge.svg?branch=main)
![Backend CI](https://github.com/DhanavelPeriyasamy/road_to_code/actions/workflows/backend-ci.yml/badge.svg?branch=main)
![Judge CI](https://github.com/DhanavelPeriyasamy/road_to_code/actions/workflows/judge-ci.yml/badge.svg?branch=main)
![Browser execution CI](https://github.com/DhanavelPeriyasamy/road_to_code/actions/workflows/browser-ci.yml/badge.svg?branch=main)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk)
![React](https://img.shields.io/badge/React-TypeScript-3178C6?logo=react)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon-4169E1?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-gVisor-2496ED?logo=docker)

## What is RoadToCode?

RoadToCode provides a structured environment for students, software engineering candidates and developers to practice programming, learn data structures and algorithms, participate in timed contests and measure their progress. It combines a browser-based development workspace with account management, a relational problem bank, a durable submission queue and an independent code evaluation service.

The production database contains **100 ordered problems and 2,500 evaluation cases**: 51 easy, 43 medium and 6 hard challenges. Every imported challenge has five public cases and twenty private cases. Topics span number logic, arrays, strings, searching, stacks, queues, linked lists, trees, graphs, dynamic programming and practical software engineering tasks. The imported bank is stored in Neon, not committed to this repository, so private test data stays confidential. A fresh local installation initializes a smaller starter library using Flyway; the production bank is managed separately.

### Why this application exists

Writing a program is only part of solving a problem. Developers also need to reason about input formats, edge cases, correctness, execution limits and performance. RoadToCode brings those activities together: read the challenge, write a solution, run it, submit it for evaluation, review the result and track improvement over time. Administrators can extend the problem library and schedule contests without changing application source code.

## Product capabilities

| Area | What it provides |
| --- | --- |
| Accounts | Dedicated registration and login pages, authenticated sessions, profile editing, password hashing and refresh-token rotation |
| Problem library | Search, topic and difficulty filters, bookmarks, numbered challenges, problem statements, constraints and public examples |
| Coding workspace | Monaco editor, Java/Python/C++/JavaScript starter files, local draft persistence, custom input, free browser runs and optional verified submissions |
| Evaluation | Independent compiler/executor, JSON-aware answer comparison, private tests, bounded execution and durable verdicts |
| Dashboard | Account-specific submission and solved-problem counts, saved challenges and contest registrations |
| Submissions | Owner-scoped history, source code, verdict, passed-case count and observed execution time |
| Contests | Timed challenges, registration, deadline checks, points and leaderboard queries |
| Community | Authenticated discussion publishing and public discussion reading |
| Administration | Role-protected problem creation, metadata editing, test-case inspection and addition, archiving and contest scheduling |
| Operations | Health endpoints, judge heartbeat status, CI workflows, Docker Compose, gateway and monitoring configuration |

The account pages are publicly accessible. Administrative operations require the server-validated ADMIN role. Public API responses contain no private expected answers or password hashes.

## Architecture

```mermaid
flowchart LR
    U[Developer browser] --> F[React on Vercel]
    F --> B[Browser runtimes: Runno / CheerpJ]
    B --> F
    F --> A[Spring Boot REST API on Render]
    A --> S[Spring Security]
    A --> P[(Neon PostgreSQL)]
    P --> Q[Durable job queue]
    Q --> J[Dedicated Java judge worker]
    J --> C[Isolated compilation]
    C --> R[Fresh gVisor execution sandbox]
    R --> E[JSON evaluator]
    E --> J
    J --> P
    P --> A
    A --> F
```

RoadToCode uses a modular, service-oriented architecture. The web application is responsible for presentation; the REST API owns authentication, validation and business rules; PostgreSQL owns persistent state; and a dedicated worker handles untrusted source code. Practice execution runs on the user's device. Verified submissions use the independent gVisor worker when connected. The web/API hosts never execute submitted programs locally.

### How a verified submission is evaluated

1. The browser sends the selected problem, language and source code to the authenticated API.
2. The API checks input size, ownership, problem availability, contest eligibility and queue capacity, then inserts the submission and its job in one database transaction.
3. The judge claims the oldest eligible job using PostgreSQL row locking with SKIP LOCKED and a renewable lease. The attempt number prevents an expired worker from publishing stale results.
4. A language-specific container compiles or validates the code. The compiled artifact is bounded and transported as base64.
5. Each case runs in a fresh sandbox, receiving only the program artifact and that case's input. The expected answer remains with the trusted evaluator.
6. The evaluator checks the program output against the stored answer, preserving exact numeric values. Native string and boolean output and supported list formats are accepted. It stops at the first failed case. Custom runs execute the supplied input without comparing an expected answer.
7. The worker commits the verdict and per-case metadata atomically. The frontend polls for account submission updates. Accepted solutions contribute to analytics and rankings.

Infrastructure errors are retried up to three attempts. Job leases recover interrupted work; an expired worker cannot overwrite a newer result. The worker heartbeat indicates recent connectivity, not a guarantee that every execution will succeed.

### Verdicts

| Verdict | Meaning |
| --- | --- |
| QUEUED / PROCESSING | Waiting for or undergoing evaluation |
| ACCEPTED | All evaluation cases passed |
| WRONG_ANSWER | Output differs from the expected result |
| COMPILATION_ERROR | Source validation or compilation failed |
| RUNTIME_ERROR | Program exited unsuccessfully |
| TIME_LIMIT_EXCEEDED | Execution exceeded its wall-clock deadline |
| MEMORY_LIMIT_EXCEEDED | Sandbox reported an out-of-memory termination |
| OUTPUT_LIMIT_EXCEEDED | A bounded output stream exceeded its limit |
| INTERNAL_ERROR | Evaluation infrastructure failure after retry exhaustion |
| COMPLETED | Custom input run finished successfully |

The independent worker reports observed wall-clock time, including container startup, and does not measure peak memory. Browser practice reports elapsed time including runtime startup, not official benchmark measurements.

## Technology stack — and why each technology is used

### Frontend

| Technology | Purpose and engineering rationale |
| --- | --- |
| React 19 | Component-based interface; reusable forms, navigation, cards and coding-workspace components keep complex interactive screens maintainable. |
| TypeScript | Typed problem, submission and account contracts catch data-shape errors at build time and improve refactoring. |
| Vite | Fast development feedback and optimized static production bundles; a small deployment footprint on Vercel. |
| React Router | Client-side navigation and protected account/administration routes without requiring a separate HTML page for each screen. |
| Monaco Editor | Language-aware source editing, syntax highlighting and editor capabilities familiar to developers using VS Code. |
| CSS / CSS variables | Responsive layouts and consistent dark/light appearance without a large component-framework dependency. |
| Lucide React | Consistent, lightweight interface icons. |
| Runno / WebAssembly / WASI | Runs Python, C++ and QuickJS on the device without a paid compilation API. |
| CheerpJ / OpenJDK | Provides a browser Java environment for eligible personal projects with attribution. |
| Playwright | Exercises runtime loading, stdin, stdout and cancellation in Chromium. |
| Vitest | Automated TypeScript unit checks for shared filtering, formatting and contest-time logic. |

### Backend and authentication

| Technology | Purpose and engineering rationale |
| --- | --- |
| Java 21 | A strongly typed language with records, modern concurrency facilities and a mature server-side ecosystem. Used by the API and judge for consistent contracts and maintainability. |
| Spring Boot 3.5 | REST controllers, dependency injection, configuration, validation, database integration and production health checks in a cohesive service. |
| Spring MVC / REST | HTTP/JSON provides a clear contract between independently deployed frontend and backend. |
| Spring Security | Centralizes authentication, role enforcement and protected API access instead of trusting client-side checks. |
| JWT / OAuth2 Resource Server | Short-lived signed access tokens support stateless API authentication; refresh tokens rotate to renew sessions. |
| BCrypt | Adaptive password hashing with work factor 12; plaintext passwords are never stored in the database. |
| Jakarta Bean Validation | Rejects malformed requests and enforces constraints at the API boundary. |
| Spring JDBC / JdbcClient | Parameterized SQL and explicit transaction control suit queue leases, row locking, ranking queries and ownership checks. An ORM is not necessary for this design. |
| HikariCP | Reuses database connections rather than opening a new connection for every web request. |
| Spring Boot Actuator | Provides a health endpoint for service checks and deployment monitoring. |
| JUnit / MockMvc | Tests API access control, registration, refresh-token rotation, database persistence and administrative operations. |
| Maven | Reproducible Java build, dependency management, test execution and application packaging. |

### Data layer

| Technology | Purpose and engineering rationale |
| --- | --- |
| PostgreSQL | Transactions, foreign keys, uniqueness constraints, indexing, aggregate SQL and row-level locks provide durable, consistent platform data. |
| Neon | Managed PostgreSQL separates persistent storage from the Render application lifecycle; a direct TLS-verified connection supports JDBC and migration locks. |
| Flyway | Versioned migrations apply database changes in order without destructive resets; schema history is maintained explicitly. |
| PostgreSQL job queue | Reuses the transactional database rather than introducing an external broker. Submission creation and job insertion are atomic; leases and SKIP LOCKED support worker recovery and concurrency. |

### Judge and deployment

| Technology | Purpose and engineering rationale |
| --- | --- |
| Java 21 judge service | Keeps compilation and evaluation independent of the API, with explicit worker lifecycle, bounded retries and concurrent heartbeat renewal. |
| Jackson | Parses JSON and compares structured values using arbitrary-precision integers and decimals, preserving correctness for large-number tasks. |
| Docker | Packages the worker and language environments consistently and applies per-container CPU, memory, PID, filesystem and output boundaries. |
| gVisor runsc | Adds a stronger isolation layer than ordinary containers for untrusted programs. The production worker requires this runtime and does not silently fall back to runc. |
| Eclipse Temurin / javac | Compiles and executes Java 21 solutions using a maintained JVM distribution. |
| CPython 3.12 | Executes Python solutions, including arbitrary-precision integer and JSON processing. |
| GCC 14 / C++20 | Compiles C++ programs for native algorithm implementations. |
| Node.js 22 | Executes JavaScript solutions with the V8 engine and standard input/output support. |
| Nginx | Optional local reverse proxy consolidates frontend and API routing. |
| Prometheus + Blackbox Exporter | Checks local HTTP endpoint availability and exposes alert rules without exposing private problem data. |
| GitHub Actions | Builds the frontend, tests the backend against disposable PostgreSQL, builds execution images and runs judge fixture and cross-service tests. |
| Docker Compose | Describes repeatable local application and dedicated runner deployments. |
| Vercel | Serves static frontend assets and supports SPA routing and API rewrites. |
| Render | Hosts the Spring Boot API container independently of the frontend. |
| Dedicated Linux runner | Separates trusted Docker control and untrusted program execution from the web/API host. |

## Database design

| Domain | Tables |
| --- | --- |
| Identity | users, refresh_tokens |
| Practice | problems, test_cases, bookmarks |
| Competitions | contests, contest_problems, contest_participants |
| Evaluation | submissions, judge_jobs, submission_results, queue_control, judge_heartbeat |
| Community | discussions |

User accounts own submissions and bookmarks. Problems own public and private cases. Contests associate problems with point values and registered participants. Every submission has a durable judge job; individual evaluated cases reference the original case IDs. The heartbeat table records the latest worker contact. Foreign keys preserve historical submissions when a problem is archived.

Production data is separate from source control. The imported 100-problem library is ordered by database ID and displayed with consecutive numbers; old problem records remain archived to preserve history.

See [database reference](docs/DATABASE.md).

## Execution boundaries and security

| Control | Configured behavior |
| --- | --- |
| Sandbox runtime | gVisor on the dedicated production runner |
| Network / host mounts | Disabled for submitted programs |
| Privileges | Non-root, all Linux capabilities dropped, no-new-privileges |
| Root filesystem | Read-only with bounded writable temporary directories |
| Resource allocation | 1 CPU; 512 MiB compile / 256 MiB execute; 64 PIDs |
| Deadlines | 30 seconds compile, 8 seconds per execution, 8 minutes per job |
| Output | 64 KiB per execution output stream; bounded compiled artifact |
| Queue limits | 10 active submissions per account; 1,000 active jobs globally |
| Case capacity | Up to 100 cases per problem; creation requires public and private cases |
| Credentials | Environment variables outside Git; separate least-privilege judge role |

Authentication uses 15-minute access tokens and rotating refresh tokens valid for seven days. Refresh tokens are stored as hashes. Public responses exclude private cases, and submitted programs never receive credentials, the Docker socket or expected answers. Custom-run output is available only to its owner.

The trusted worker controls Docker on its isolated host; this is root-equivalent access on that host. Container security is not absolute. Public deployment requires a hardened, patched runner, reviewed and pinned runtime images, network restrictions, gVisor staging tests, abuse controls and independent security review. See [security design](docs/SECURITY.md).

## Repository layout

```text
RoadToCode/
├── frontend/              React, TypeScript, Monaco, API client, tests
├── backend/               Java 21, Spring Boot REST API
│   └── src/main/
│       ├── java/com/codearena/
│       │   ├── controller/     HTTP contracts
│       │   ├── service/        Business rules
│       │   ├── repository/     Parameterized SQL
│       │   ├── dto/            Validated request/response records
│       │   ├── entity/         Account model
│       │   ├── security/       Principal identification
│       │   ├── config/         Security and initialization
│       │   └── exception/      API error handling
│       └── resources/db/migration/
├── judge-service/
│   └── src/main/java/com/codearena/judge/
│       ├── compiler/          Compile/validate source
│       ├── executor/          Run compiled artifact
│       ├── sandbox/           Isolated container lifecycle
│       ├── evaluator/         JSON comparison and verdicts
│       ├── worker/            Leases, retries and persistence
│       └── model/             Job and result types
├── execution-images/      Java, Python, C++, JavaScript images
├── infrastructure/        Gateway, monitoring, runner scripts
├── docs/                  Architecture, database, API, security, deployment
├── .github/workflows/     Frontend, backend and judge CI
├── docker-compose.yml
├── docker-compose.neon.yml
├── docker-compose.judge.yml
├── .env.example
└── README.md
```

## Run locally

Requirements: Git, Docker Engine/Desktop and Docker Compose. For module development, Java 21, Maven and Node.js 22 are also required.

```bash
git clone https://github.com/DhanavelPeriyasamy/road_to_code.git
cd road_to_code
cp .env.example .env
```

On Windows PowerShell, use `Copy-Item .env.example .env` instead of cp. Populate POSTGRES_PASSWORD and a cryptographically random JWT_SECRET (at least 32 bytes). Optional administrator bootstrap requires ADMIN_EMAIL, ADMIN_USERNAME and ADMIN_PASSWORD together; use a unique password of at least 12 characters. Remove bootstrap credentials after provisioning.

```bash
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Database-aware health: http://localhost:8080/actuator/health
- Judge connectivity: http://localhost:8080/api/judge/status

Local Compose starts the web application, API and PostgreSQL. The independent evaluation worker is intentionally not started on the web host. For a dedicated Linux runner, follow [the judge deployment procedure](docs/DEPLOYMENT.md#dedicated-judge-host).

### Development commands

```bash
npm run install:frontend
npm --prefix frontend test
npm run test:neon
npm run build
mvn -B -f backend/pom.xml verify
mvn -B -f judge-service/pom.xml verify
```

Database and execution integration tests require their documented environment flags and disposable infrastructure. Ordinary Maven runs may skip those tests when prerequisites are absent. Never use production Neon for integration tests. GitHub Actions supplies the disposable database, real API and trusted fixture execution environment.

## Free browser-based practice

Run code executes on the user's device with Runno WebAssembly/WASI (Python, C++, QuickJS JavaScript) and CheerpJ OpenJDK (Java). Java uses a fixed compiler bridge served by Render on a separate origin. Set the backend CORS_ORIGINS to the exact deployed frontend origin, and set VITE_API_URL (or VITE_JAVA_RUNNER_URL for the separate Java asset host) at frontend build time. No per-execution API key is required for browser practice. Private cases and official rankings remain server-side. Run checks every public example with ordinary typed input, and enables Submit only after all cases pass for the current source and language. Submit rechecks all public and private cases using the independent judge; only ACCEPTED results count as solved. Public input is converted to native scalar lines, ordered tuple arguments and length-prefixed arrays without altering stored test data. Exact output validation supports ordinary string/boolean/numeric results and structured lists. See [browser execution](docs/BROWSER_EXECUTION.md) for runtime versions, input compatibility, attribution, isolation requirements and verification.

## Deployment topology

| Service | Endpoint or host |
| --- | --- |
| Frontend | [RoadToCode on Vercel](https://roadtocodebyds.vercel.app) |
| API | [Spring Boot health](https://roadtocode-um21.onrender.com/actuator/health) |
| Database | Neon PostgreSQL production branch |
| Optional verified judge | Separate hardened Linux host with Docker and registered gVisor runsc |

Vercel uses VITE_API_URL or the configured same-origin API rewrite. Render uses DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD, JWT_SECRET and CORS_ORIGINS. Only the trusted judge receives its own JUDGE_DATABASE_URL, JUDGE_DATABASE_USER and JUDGE_DATABASE_PASSWORD. No database credentials or signing keys belong in frontend environment variables.

RoadToCode has three application components: the React frontend, the Spring Boot API and the independent judge. Browser practice requires no execution server or per-execution credentials. The independent gVisor worker is required for Submit and verified solved status. When unavailable, the Submit action reports service unavailability without issuing a false accepted result. Existing queued records remain intact. CI badges describe automated build/test results, not the availability of external hosting. See [deployment instructions](docs/DEPLOYMENT.md) for TLS configuration, role provisioning, runtime setup, cleanup and staging verification.

## API overview

| Endpoint | Purpose |
| --- | --- |
| POST /api/auth/register, /api/auth/login | Create an account or sign in |
| GET /api/problems | Ordered active library |
| GET /api/problems/{slug} | Problem and public examples |
| POST /api/code/run | Custom-input execution request |
| POST /api/submissions | Queue full evaluation |
| GET /api/submissions/{id} | Owner-scoped submission result |
| GET /api/judge/status | Recent worker connectivity and aggregate queue state |
| GET /api/solved | Authenticated, persistent list of solved problem slugs |
| GET /api/analytics/me | Account-specific statistics |
| GET /api/leaderboard | Server-computed rankings |
| POST /api/admin/problems | Publish a challenge (administrator) |
| GET/POST /api/admin/problems/{id}/test-cases | Inspect/add evaluation cases (administrator) |

See [full REST API reference](docs/API.md).

## Verification and operations

GitHub Actions checks the frontend, API, judge and browser runtimes. Browser tests exercise stdin, output, compilation errors and cancellation in Chromium. Frontend tests and production compilation validate client-side contracts; backend tests cover identity, ownership, protected operations and transactional persistence; judge tests cover numeric precision, isolation fixtures, worker fencing and retries, and API-to-worker evaluation on disposable PostgreSQL. CI executes trusted fixture programs under ordinary Docker on ephemeral runners; this is not a substitute for gVisor verification on the production runner.

Optional local monitoring can be enabled with `docker compose --profile gateway --profile monitoring up -d --build`. The worker host has a cleanup timer and queue status SQL for operational inspection. Alert notifications require a separately configured notification integration.

## Documentation

- [Free browser execution](docs/BROWSER_EXECUTION.md)
- [System architecture](docs/ARCHITECTURE.md)
- [Database design](docs/DATABASE.md)
- [REST API](docs/API.md)
- [Deployment and operations](docs/DEPLOYMENT.md)
- [Security controls](docs/SECURITY.md)
- [Engineering milestones and operational readiness](docs/ROADMAP.md)
- [Contributing](CONTRIBUTING.md)
- [Security reporting](SECURITY.md)

## Author

**Dhanavel Periyasamy** — [GitHub](https://github.com/DhanavelPeriyasamy) · [LinkedIn](https://www.linkedin.com/in/dhanavelperiyasamy/)

RoadToCode is my coding practice and full-stack software engineering project. It combines a React workspace with a Java API, PostgreSQL and an independent execution worker.

## License

See [LICENSE](LICENSE) for the repository's current rights notice. No additional license rights are asserted here.

---

**RoadToCode — A journey from writing code to building reliable software.**
