# RoadToCode

> **Code. Compete. Improve.**

**Online Coding Judge & Competitive Programming Platform**

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)

**Created and maintained by [Dhanavel Periyasamy](https://github.com/DhanavelPeriyasamy)**

[Overview](#overview) · [Development status](#development-status) · [Architecture](#system-architecture) · [Setup](#getting-started) · [Milestones](#engineering-milestones) · [Documentation](#documentation)

---

## Overview

RoadToCode is my full-stack software engineering project focused on building an online coding judge and competitive programming platform. My goal is to create a single environment where developers can practise programming, solve algorithmic challenges, receive automated feedback on their solutions, participate in contests and understand their progress through performance analytics.

The project is inspired by the workflows of platforms such as LeetCode, HackerRank and CodeChef, but is being designed as an independent application. I want to explore not only the user experience of a coding platform but also the engineering challenges behind reliable code evaluation, database consistency, concurrent processing and secure execution of untrusted programs.

I have organized the repository into a React frontend, a Java Spring Boot backend, a separate judge service, language execution images, infrastructure configuration and technical documentation. This separation gives me a foundation for developing and testing each component independently.

## Project objectives

- Build an intuitive coding workspace with a searchable problem library.
- Design REST APIs and relational data models for users, challenges and submissions.
- Implement asynchronous, durable submission processing and automated test-case evaluation.
- Keep submitted programs isolated from the main application and its data.
- Support multiple programming languages through a common execution interface.
- Create competitive contests, deterministic ranking rules and personal performance dashboards.
- Establish repeatable builds, automated tests, documented setup and secure deployment practices.

## Development status

**Current release: frontend and service foundations.**

The repository contains an interactive React frontend, a Spring Boot initial, an execution-disabled judge initial, configuration files and technical documentation. Practice content and user activity currently use browser-local storage. Real authentication, server APIs, database integration, code evaluation and server-enforced contests are not yet implemented. Build and security validation are pending.

| Component | Current state |
| --- | --- |
| React + TypeScript frontend | Interactive 16-route frontend, responsive themes, editor and local state added |
| Java 21 + Spring Boot backend | Application entry point and Maven configuration added |
| Judge service | Independent Java module with execution-disabled configuration |
| PostgreSQL | Docker Compose service defined; API integration pending |
| Language images | Java, Python, C/C++ and JavaScript base-image templates added |
| Docker infrastructure | Development Dockerfiles and Compose configuration added |
| GitHub Actions | Frontend build/test workflow configured; backend and judge workflow templates are manual |
| Documentation | Architecture, database, API, security, roadmap and deployment notes added |
| Authentication and authorization | Local profile UI; account service integration outstanding |
| Problem library and Monaco Editor | 10 coding problems, search, filters, bookmarks and editor |
| Secure code execution and automated judging | Integration outstanding |
| Contest management and leaderboards | Local practice registration, timer and rankings interface |
| Performance analytics and admin dashboard | Local activity analytics and problem management interface; server authorization outstanding |
| Automated test suites and production deployment | Frontend utility tests added; comprehensive testing and deployment outstanding |

The status above reflects the repository, rather than an assumed completed application. I will update it as features are implemented and verified.

## Technology stack

| Layer | Technology | Status |
| --- | --- | --- |
| Frontend | React, TypeScript, Vite, React Router, Lucide | Interactive frontend |
| UI | Responsive CSS, Inter, JetBrains Mono, custom SVG logo | Implemented; Tailwind optional |
| Code editor | Monaco Editor | Integrated into workspace; build validation pending |
| Backend | Java 21, Spring Boot, Spring Web, Maven | foundation |
| Database | PostgreSQL | Compose configuration |
| Persistence | Spring Data JPA, Hibernate, Flyway | Integration outstanding |
| Security | Spring Security, JWT, password hashing | Integration outstanding |
| Judge | Java worker and Docker-based execution images | foundation; execution disabled |
| Queue | Durable PostgreSQL jobs; RabbitMQ in advanced phase | Integration outstanding |
| Caching | Redis | Advanced phase |
| Live updates | Server-Sent Events or WebSocket | Integration outstanding |
| Analytics | CSS charts and local activity metrics | Local analytics; Recharts optional |
| API documentation | OpenAPI / Swagger | Integration outstanding |
| Testing | JUnit, Mockito, Testcontainers, Vitest, Playwright | Additional tests outstanding; backend test dependency configured |
| DevOps | Git, GitHub, Docker Compose, GitHub Actions | foundation |
| Monitoring and deployment | Spring Boot Actuator, Nginx, Linux worker infrastructure | Integration outstanding |

initial dependency versions must be reviewed, updated and tested before a release.

## Platform capabilities and integration scope

| Module | Intended functionality |
| --- | --- |
| Authentication | Registration, login, password reset and role-based access |
| Problem library | Difficulty levels, topic tags, constraints, examples, search and filters |
| Coding workspace | Syntax highlighting, language selection, initial code and custom input |
| Online judge | Compilation, execution and automated comparison with expected outputs |
| Submissions | Verdicts, test-case counts, history, runtime and memory statistics |
| Contests | Scheduled competitions, registration, timers and server-side deadlines |
| Leaderboards | Global, weekly and contest-specific rankings |
| User profile | Solved problems, achievements, streaks and contest history |
| Analytics | Topic-wise progress, acceptance rate and language usage |
| Administration | Problem and test-case management, contest configuration and monitoring |
| Community | Discussions, explanations, notifications and daily challenges |

### User interface

RoadToCode uses a clean, developer-focused interface with dark and light modes. The dark palette uses `#0B1120` for the background, `#111827` for surfaces, `#6366F1` for primary actions, `#22C55E` for success and `#F43F5E` for errors.

| Page | Route |
| --- | --- |
| Landing | `/` |
| Login / Registration | `/login`, `/register` |
| Dashboard | `/dashboard` |
| Problem library | `/problems` |
| Coding workspace | `/problems/:slug` |
| Submission history / details | `/submissions`, `/submissions/:id` |
| Contests / contest workspace | `/contests`, `/contests/:id` |
| Leaderboard | `/leaderboard` |
| Public profile | `/profile/:username` |
| Performance analytics | `/analytics` |
| Discussions / settings | `/discussions`, `/settings` |
| Admin dashboard | `/admin` |

The frontend implements all listed routes, including local profile flows, an interactive problem library, Monaco workspace, local submissions, contests, leaderboard, analytics, discussions, settings and problem management. The logo combines a road with code brackets. Screenshots and verified build results will be added after validation.

## System architecture

My architectural approach separates business logic, persistent data and the execution of submitted code. The following diagram defines the architecture; the evaluation and data services still require integration.

```mermaid
flowchart TD
    U["Developer / Administrator"] --> F["React + TypeScript frontend"]
    F -->|REST / SSE| A["Spring Boot API"]
    A --> P[("PostgreSQL")]
    A --> Q["Durable submission queue"]
    Q --> J["Independent judge worker"]
    J --> S["Restricted execution sandbox"]
    S --> J
    J -->|Verdict and metrics| P
    A -.-> R[("Redis - optional")]
    P --> A
```

| Component | Responsibility |
| --- | --- |
| Frontend | User interface, editing, problem browsing and result presentation |
| Backend | Authentication, business rules, REST contracts and authorization |
| Database | Users, problems, test cases, submissions, contests and scores |
| Job queue | Durable scheduling, retries, leasing and backpressure |
| Judge worker | Compilation, test orchestration, result collection and cleanup |
| Sandbox | Restricted execution with enforced resource budgets |
| Optional cache | Frequently read rankings and other derived data |

The API must never execute submitted source code directly. The judge is intended to run on dedicated, isolated infrastructure with strictly scoped credentials.

### Submission lifecycle

```mermaid
sequenceDiagram
    participant User
    participant API as Spring Boot API
    participant DB as Database / durable queue
    participant Judge as Judge worker
    participant Sandbox
    User->>API: Submit source code
    API->>DB: Validate and persist QUEUED job
    API-->>User: HTTP 202 and submission ID
    Judge->>DB: Claim job with lease
    Judge->>Sandbox: Compile and evaluate tests
    Sandbox-->>Judge: Output, exit status, metrics
    Judge->>DB: Persist verdict and finish job
    User->>API: Request submission result
    API-->>User: Verdict and permitted metrics
```

A durable queue and idempotent result updates are important so that interrupted jobs can recover without incorrectly awarding points or recording duplicate results.

## Online judge design

I plan to implement a common language-executor interface, with one strategy per supported language. Java will be the first complete implementation, followed by additional languages once evaluation and isolation have been validated.

| Language | Target runtime | Priority |
| --- | --- | --- |
| Java | OpenJDK 21 | First implementation |
| Python | Python 3 | Phase 2 |
| C | GCC | Phase 2 |
| C++ | G++ | Phase 2 |
| JavaScript | Node.js | Phase 3 |

The existing Dockerfiles define language runtime images. They do not provide a working compiler service or a secure sandbox.

### Expected verdicts

| Verdict | Meaning |
| --- | --- |
| QUEUED | Waiting for a worker |
| PROCESSING | Claimed by a judge worker |
| ACCEPTED | All required tests passed |
| WRONG_ANSWER | Output failed comparison |
| COMPILATION_ERROR | Compilation unsuccessful |
| RUNTIME_ERROR | Execution terminated unsuccessfully |
| TIME_LIMIT_EXCEEDED | Execution exceeded its time budget |
| MEMORY_LIMIT_EXCEEDED | Confirmed memory-budget violation |
| OUTPUT_LIMIT_EXCEEDED | Output exceeded the permitted size |
| INTERNAL_ERROR | Judge infrastructure failed |

### Execution resource requirements

| Control | Starting target |
| --- | --- |
| Execution time | 2 seconds per test case |
| Compilation time | 15 seconds |
| Memory | 256 MB; adjusted for language overhead |
| CPU | 1 CPU |
| Maximum output / source size | 64 KB each |
| Network | Disabled for submitted programs |
| Privileges | Non-root, no privilege escalation |
| File system | Read-only root, bounded temporary workspace |
| Process count | Restricted |
| Cleanup | Remove temporary execution resources after every job |

These are configuration requirements; enforcement requires the evaluation service.

## Database design

PostgreSQL will be the source of truth. I plan to use Flyway for version-controlled migrations and enforce data integrity through primary keys, foreign keys, uniqueness constraints, indexes and transactions.

| Table | Selected fields / purpose |
| --- | --- |
| `users` | id, username, email, password_hash, role |
| `problems` | id, title, slug, description, difficulty, constraints |
| `test_cases` | problem_id, input, expected_output, is_hidden |
| `submissions` | user_id, problem_id, language, source_code, status |
| `submission_results` | submission_id, test_case_id, verdict, runtime_ms, memory |
| `judge_jobs` | submission_id, attempts, status, lease_until |
| `languages` | name, version, execution configuration |
| `tags`, `problem_tags` | Topic classification |
| `contests`, `contest_problems` | Contest schedules and problem points |
| `contest_participants`, `contest_scores` | Registration, score and penalty |
| `user_statistics` | Solved count and submission statistics |
| `achievements`, `user_achievements` | Milestones and rewards |
| `discussions`, `comments` | Community content |
| `notifications`, `audit_logs` | Alerts and administrative audit history |

```mermaid
erDiagram
    USERS ||--o{ SUBMISSIONS : creates
    PROBLEMS ||--o{ SUBMISSIONS : receives
    PROBLEMS ||--o{ TEST_CASES : contains
    SUBMISSIONS ||--o{ SUBMISSION_RESULTS : produces
    TEST_CASES ||--o{ SUBMISSION_RESULTS : evaluates
    SUBMISSIONS ||--o{ JUDGE_JOBS : schedules
    USERS ||--o{ CONTEST_PARTICIPANTS : joins
    CONTESTS ||--o{ CONTEST_PARTICIPANTS : includes
    CONTESTS ||--o{ CONTEST_PROBLEMS : contains
    PROBLEMS ||--o{ CONTEST_PROBLEMS : appears_in
```

The migration directory is present; schema migrations and persistence integration remain outstanding. Hidden tests will not be returned to ordinary clients.

## REST API design

The following contracts define the API integration scope. The frontend currently stores activity locally; these endpoints are not connected.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate |
| POST | `/api/auth/refresh` | Refresh a session |
| GET | `/api/problems` | Browse and filter problems |
| GET | `/api/problems/{slug}` | Read a problem |
| POST | `/api/code/run` | Run example/custom input |
| POST | `/api/submissions` | Queue a solution |
| GET | `/api/submissions/{id}` | Read a submission result |
| GET | `/api/submissions/me` | Read personal submission history |
| GET | `/api/contests` | List contests |
| POST | `/api/contests/{id}/register` | Register for a contest |
| POST | `/api/contests/{id}/submit` | Submit a contest solution |
| GET | `/api/contests/{id}/leaderboard` | Read contest rankings |
| GET | `/api/leaderboard` | Read global rankings |
| GET | `/api/users/{username}` | Read public profile |
| GET | `/api/analytics/me` | Read personal statistics |
| POST | `/api/admin/problems` | Create a problem |
| POST | `/api/admin/problems/{id}/test-cases` | Add test cases |
| PUT | `/api/admin/problems/{id}` | Update a problem |
| DELETE | `/api/admin/problems/{id}` | Delete or archive a problem |
| POST | `/api/admin/contests` | Create a contest |

### Submission contract

Request:

```json
{
  "problemId": 1,
  "language": "JAVA",
  "sourceCode": "public class Main { public static void main(String[] args) {} }"
}
```

Expected immediate response — HTTP 202:

```json
{
  "submissionId": 1024,
  "status": "QUEUED"
}
```

Example response schema:

```json
{
  "submissionId": 1024,
  "status": "ACCEPTED",
  "passedTestCases": 15,
  "totalTestCases": 15,
  "runtimeMs": 12,
  "memoryKb": 43008
}
```

## Problem library and contests

My initial release target is 50 original or appropriately licensed coding problems with at least 500 test cases. I intend to cover mathematics, arrays, strings, searching, sorting, stacks, queues, hashing, linked lists, trees, graphs and dynamic programming.

| Difficulty | Target problems | Contest point values |
| --- | ---: | ---: |
| Easy | 25 | 100 |
| Medium | 18 | 200 |
| Hard | 7 | 300 |
| Total | 50 | — |

Contest scoring will be calculated on the server. A participant should receive points only once per solved contest problem. Rankings will sort by descending score, ascending time penalty and a deterministic tie-breaker. Deadlines and eligibility must be enforced by the server, not the browser.

### Performance analytics

The analytics design tracks distinct problems solved, acceptance rate, difficulty distribution, topic-wise performance, coding streaks, language usage, runtime and memory trends, weekly progress and contest rankings. Metrics will be calculated from actual submissions, with infrastructure failures excluded from acceptance-rate calculations.

## Repository structure

```text
RoadToCode/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── layouts/
│   │   ├── hooks/
│   │   ├── services/
│   │   ├── context/
│   │   ├── types/
│   │   ├── utils/
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── tests/
│   ├── index.html
│   ├── package.json
│   └── Dockerfile
├── backend/
│   ├── src/main/java/com/codearena/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   ├── security/
│   │   ├── config/
│   │   ├── exception/
│   │   └── CodeArenaApplication.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/
│   ├── src/test/
│   ├── pom.xml
│   └── Dockerfile
├── judge-service/
│   ├── src/main/java/com/codearena/judge/
│   │   ├── executor/
│   │   ├── compiler/
│   │   ├── sandbox/
│   │   ├── evaluator/
│   │   ├── worker/
│   │   ├── model/
│   │   └── JudgeApplication.java
│   ├── src/test/
│   ├── pom.xml
│   └── Dockerfile
├── execution-images/
│   ├── java/Dockerfile
│   ├── python/Dockerfile
│   ├── cpp/Dockerfile
│   └── javascript/Dockerfile
├── infrastructure/
│   ├── nginx/
│   ├── monitoring/
│   └── scripts/
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── API.md
│   ├── SECURITY.md
│   ├── ROADMAP.md
│   ├── DEPLOYMENT.md
│   └── screenshots/
├── .github/workflows/
│   ├── backend-ci.yml
│   ├── frontend-ci.yml
│   └── judge-ci.yml
├── docker-compose.yml
├── .env.example
├── .gitignore
├── CONTRIBUTING.md
├── SECURITY.md
├── LICENSE
└── README.md
```

Empty package directories contain `.gitkeep` files. The Java namespace `com.codearena` and class `CodeArenaApplication` are retained from the initial foundation; the public project name is RoadToCode.

## Getting started

### Prerequisites

- [Git](https://git-scm.com/downloads)
- [Java Development Kit 21](https://adoptium.net/)
- [Apache Maven](https://maven.apache.org/download.cgi)
- [Node.js 22](https://nodejs.org/) and npm
- [Docker Desktop / Docker Engine and Compose](https://docs.docker.com/get-docker/)

### Clone the repository

```bash
git clone https://github.com/DhanavelPeriyasamy/RoadToCode.git
cd RoadToCode
```

### Option 1 — Local Docker development

Copy the environment template. On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

On Linux or macOS:

```bash
cp .env.example .env
```

Edit `.env` and replace the example database password with a local development password. Do not commit this file.

```dotenv
POSTGRES_DB=roadtocode
POSTGRES_USER=roadtocode
POSTGRES_PASSWORD=replace-with-your-local-password
```

Then, from the repository root:

```bash
docker compose up --build
```

| Service | Development address |
| --- | --- |
| React frontend | http://localhost:5173 |
| Spring Boot initial | http://localhost:8080 |
| PostgreSQL | Internal Compose network |

The backend does not yet contain application endpoints or a PostgreSQL connection; a response such as HTTP 404 at its root is expected. The judge is not enabled by Compose. These setup commands describe the intended local foundation workflow and have not yet been validated end to end.

To stop the development environment:

```bash
docker compose down
```

### Option 2 — Run modules independently

Frontend (from repository root):

```bash
cd frontend
npm install
npm run dev
```

Backend (in a separate terminal from repository root):

```bash
cd backend
mvn spring-boot:run
```

Judge initial (from repository root):

```bash
cd judge-service
mvn package
java -cp target/roadtocode-judge-0.1.0-SNAPSHOT.jar com.codearena.judge.JudgeApplication
```

The judge module reports its service availability. No submitted code runs until the execution service is implemented.

## Testing and continuous integration

Separate GitHub Actions workflows are available. The frontend workflow runs unit tests and a production build for relevant pushes and pull requests, and can also be started manually. Backend and judge templates remain manual. Passing workflow results and overall test coverage have not yet been established.

| Command | Purpose |
| --- | --- |
| `cd frontend && npm install && npm run build` | Type-check and build the frontend |
| `cd frontend && npm test` | Run frontend utility tests |
| `cd backend && mvn verify` | Compile and run available backend checks |
| `cd judge-service && mvn verify` | Compile and run available judge checks |

My testing strategy covers correct and incorrect solutions, compilation failures, execution budgets, hidden-test protection, authorization, expired sessions, duplicate scores, contest deadlines, concurrent jobs, interrupted workers, database outages and resource cleanup.

The first release targets are 50+ problems, 500+ test cases, 4–5 supported languages, 50+ automated tests, 80%+ core-service coverage and a verified controlled workload of 10+ concurrent submissions. These are goals, not achieved benchmarks.

## Security and deployment

> [!IMPORTANT]
> RoadToCode is an early development foundation. It does not currently implement a secure sandbox and must not be deployed as a public service for executing untrusted code.

Docker alone is not an adequate security boundary for a public online judge. Before enabling public submissions, I plan to establish dedicated worker infrastructure, stronger sandbox isolation such as gVisor or microVMs, network restrictions, non-root execution, resource quotas, bounded output, safe temporary storage, least-privilege credentials, rate limiting and security tests. The Docker socket and application secrets must never be accessible to submitted programs.

Local development is based on Docker Compose. The target deployment separates the public web/API host from the judge host and private data infrastructure. Until that design is implemented and reviewed, any public portfolio practice should be read-only or have execution disabled.

See [SECURITY.md](SECURITY.md) and [execution security design](docs/SECURITY.md).

## Engineering milestones

The engineering milestones prioritize evaluation reliability, core workflows, security, testing and deployment.

| Phase | Sequence (days) | Deliverables |
| --- | --- | --- |
| Foundation | 1–3 | Repository, initial modules, database integration and migrations |
| Authentication | 4–6 | User model, registration, JWT and protected routes |
| Problem library | 7–9 | Problem CRUD, hidden tests, search and filters |
| Judge engine | 10–15 | Java execution, evaluation, limits, queue and recovery |
| Coding workspace | 16–18 | Monaco Editor, run/submit integration and history |
| Contests | 19–22 | Registration, deadlines, scoring and leaderboards |
| Analytics and admin | 23–25 | Profile, statistics, administration |
| Release preparation | 26–30 | Tests, security checks, CI, documentation and practice |

- [x] Create public GitHub repository and project directory structure.
- [x] Add React, Spring Boot and judge-service initial files.
- [x] Add development Docker configuration, language image templates and CI templates.
- [x] Document architecture, database design, API, security and deployment goals.
- [x] Add responsive frontend routes, custom logo, editor, practice problem library, local submission history, contests and analytics.
- [x] Add frontend utility tests and build/test workflow.
- [ ] Validate builds and configure backend persistent storage.
- [ ] Connect real authentication, authorization and coding problem management APIs.
- [ ] Implement and test the isolated judge and submission workflow.
- [ ] Connect contest, ranking and analytics features to authoritative server data.
- [ ] Complete test suites, security review and reproducible deployment.
- [ ] Publish a verified release with screenshots and product walkthrough.

### Release milestones

| Version target | Scope |
| --- | --- |
| v0.1.0 | Foundation, authentication and persistence |
| v0.2.0 | Problem library and coding workspace |
| v0.3.0 | Java judge and submission evaluation |
| v0.4.0 | Contests and leaderboards |
| v0.5.0 | Analytics and additional languages |
| v1.0.0 | Tested and documented portfolio release |

## Extended capabilities

After the core platform is stable, I would like to explore AI-assisted hints, time-complexity explanations, code similarity analysis, personalized recommendations, mock coding interviews, real-time collaboration, distributed judge workers, Redis-based leaderboard caching and centralized monitoring with Prometheus and Grafana.

## Engineering concepts

Through RoadToCode, I aim to apply object-oriented programming, SOLID principles, Strategy and Factory patterns for language execution, layered application design, REST APIs, relational database modeling, transactions, asynchronous processing, concurrency, operating-system resource management, secure software development, containerization and CI/CD.

## Documentation

| Document | Description |
| --- | --- |
| [Architecture](docs/ARCHITECTURE.md) | Component responsibilities and system design |
| [Database](docs/DATABASE.md) | specified entities and data integrity |
| [API](docs/API.md) | specified REST contracts |
| [Security](docs/SECURITY.md) | Execution isolation and threat considerations |
| [Roadmap](docs/ROADMAP.md) | Development milestones |
| [Deployment](docs/DEPLOYMENT.md) | Local development and deployment strategy |
| [Contributing](CONTRIBUTING.md) | Contribution guidelines |

## Contributing

Suggestions, issue reports and focused pull requests are welcome. Please follow [CONTRIBUTING.md](CONTRIBUTING.md), include tests where appropriate and avoid committing credentials, private test cases or personal data.

## Author

**Dhanavel Periyasamy**  
Software Engineering Portfolio

I created RoadToCode as a personal engineering project to deepen my understanding of Java development, full-stack applications, algorithms, system design and secure execution infrastructure. My objective is to build a platform whose architecture and implementation I can understand, explain, test and continuously improve.

- GitHub: [DhanavelPeriyasamy](https://github.com/DhanavelPeriyasamy)
- LinkedIn: [Dhanavel Periyasamy](https://www.linkedin.com/in/dhanavelperiyasamy/)
- Project: [RoadToCode repository](https://github.com/DhanavelPeriyasamy/RoadToCode)

## License

Licensing terms have not been selected. See [LICENSE](LICENSE). Public visibility does not itself grant an open-source license.

---

**RoadToCode — A journey from writing code to building reliable software.**
