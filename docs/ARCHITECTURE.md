# RoadToCode architecture

## Service topology

```mermaid
flowchart TD
 B[Browser / React / Monaco] --> V[Vercel]
 V --> A[Render Spring Boot API]
 A --> P[(Neon PostgreSQL)]
 P --> W[Dedicated Linux judge worker]
 W --> C[Isolated compilation container]
 W --> R[Fresh execution container per case]
 R --> W
 W --> P
```

The API validates account ownership and admissions, persists a submission and judge job in one transaction, and returns HTTP 202. The judge uses a separate database identity and a two-minute renewable lease. PostgreSQL row locking with SKIP LOCKED permits multiple workers. The monotonically increasing attempt number fences stale workers. Results and the final state commit atomically. Infrastructure failures retry up to three attempts; expired exhausted leases become INTERNAL_ERROR. The worker runs one job at a time.

Compilation uses a language-specific sandbox. A bounded base64-encoded artifact is transported over stdin/stdout; no untrusted archive is extracted on the host. Each evaluation starts a separate sandbox with the artifact and a single input. The expected answer never enters a sandbox. The host evaluator compares JSON with arbitrary-precision numeric handling; legacy plain-text cases use trimmed exact matching. Evaluation stops on the first failure. A custom run stores bounded user output; submitted solutions expose only aggregate verdicts.

Limits: 64 KiB source, 64 KiB output (stdout and stderr each), 30-second compile, 8-second per-case wall deadline, 8-minute job deadline, 512 MiB compile / 256 MiB execute, one CPU, 64 PIDs, bounded tmpfs. Runtime is observed wall time including container start; peak memory is not measured. User code is never executed by the web/API host.

Local Compose includes optional gateway and HTTP availability monitoring. Production frontend, API and database remain separate from the dedicated execution host. See [deployment](DEPLOYMENT.md) and [security](SECURITY.md).

The heartbeat API exposes only aggregate queue counts and recent worker contact. Problem library listing uses two bounded database queries rather than one query per problem. Administration enforces a maximum of 100 cases under row-level locking.

## Hosted execution alternative

The optional scheduled Spring Boot worker claims the same queue with fenced leases and reserves a daily case budget in PostgreSQL. It submits source and stdin to Judge0 CE over HTTPS and polls for a result token. Local JSON comparison uses private expected outputs. The external provider receives hidden inputs, not expected answers. See JUDGE0.md for limits and the privacy boundary.
