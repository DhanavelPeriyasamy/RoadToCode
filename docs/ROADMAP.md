# Engineering milestones

## Completed

- Responsive workspace, authentication, account pages and administration.
- Spring Boot API, PostgreSQL migrations, contests, rankings and transactional submission queue.
- Production library: 100 problems, each with 5 public and 20 private cases.
- Browser runtimes for Java, Python, C++ and JavaScript.
- Native input, public-case validation, submission gating and persistent solved history.
- Independent compiler, sandbox, evaluator and queue worker.
- Four language images, restricted database role and runner deployment configuration.
- Frontend, backend, browser and judge integration tests.

## Operations

- Provision and harden the independent Linux judge host.
- Verify runtime isolation under gVisor and review image digests.
- Deploy the worker with a restricted Neon role; verify live private evaluation.
- Add edge rate limits, load tests and peak-memory telemetry.
