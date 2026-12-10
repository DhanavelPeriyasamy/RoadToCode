# Deployment

## Local stack

Copy .env.example to .env. Set POSTGRES_PASSWORD and JWT_SECRET (at least 32 random bytes). Optional ADMIN_EMAIL, ADMIN_USERNAME and ADMIN_PASSWORD create an administrator. Run docker compose up --build from the repository root.

Frontend: localhost:5173. Backend health: localhost:8080/actuator/health. PostgreSQL is not published externally.

## Hosted services

Deploy PostgreSQL and the Java backend to infrastructure that supports persistent databases and Java containers. Configure DATABASE_URL (JDBC PostgreSQL URL), DATABASE_USER, DATABASE_PASSWORD, JWT_SECRET and CORS_ORIGINS. PORT is optional. Use TLS and restrict access to the database.

Vercel serves the frontend only. Set VITE_API_URL to the deployed backend HTTPS origin, then redeploy the frontend. CORS_ORIGINS must list the exact frontend origins, separated by commas. Do not expose JWT_SECRET or database credentials as frontend variables.

The judge is a separate deployment on a dedicated Linux execution host. Queue entries remain pending until that worker is connected.

## Neon PostgreSQL

Use the existing Neon project and its intended branch. Substitute your organization and project IDs. From the repository root:

```bash
npm install -g neon@latest
neon init -y --org-id YOUR_ORG_ID --project-id YOUR_PROJECT_ID --branch production --services postgres
neon deploy
```

If global installation fails, use npx neon@latest in place of neon. Complete interactive authentication in your own browser. The CLI writes database credentials to .env.local or .env; these files are ignored by Git. Do not publish them or paste the connection URI into chat. Keep JWT_SECRET separately configured (minimum 32 random bytes).

Use a direct connection (DATABASE_URL_UNPOOLED, DIRECT_URL, or direct DATABASE_URL) for JDBC and Flyway. The launcher converts the URI to a JDBC URL, separates the role/password and enforces TLS hostname and certificate validation using the Java trust store, plus channel binding. This avoids an extra pooler between HikariCP and PostgreSQL and allows Flyway's migration locks to operate on a native session. If the CLI returns only a pooled URL, retrieve the direct connection from Neon and place it in DATABASE_URL_UNPOOLED locally.

```bash
npm run install:frontend
npm run build
npm run test:neon
npm run neon:start
```

Docker Desktop must be running. The Neon-specific Compose configuration starts only the frontend and backend; it does not create a local PostgreSQL container. Flyway applies migrations to the connected Neon database. Verify the branch before startup because migrations change the database.

Visit http://localhost:5173 and http://localhost:8080/actuator/health. Confirm /api/problems returns records, register a dedicated test account, log in and save a bookmark; reload and confirm persistence. For production, prefer read-only smoke checks and test account writes on a separate development branch. To stop the local stack, use Ctrl+C or npm run neon:stop.

For Render, set DATABASE_URL to jdbc:postgresql://DIRECT_HOST/DATABASE?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory&channelBinding=require, and set DATABASE_USER and DATABASE_PASSWORD separately. Set JWT_SECRET and the Vercel CORS origin. Do not include secrets in Vercel environment variables. The frontend only needs the backend HTTPS origin as VITE_API_URL.

## Production website routing

Vercel forwards /api requests to https://roadtocode-um21.onrender.com. The SPA fallback handles browser routes including /login, /register and /admin. VITE_API_URL can override the proxy for a separately deployed frontend. No database secrets are required by Vercel. Configure Render with the Neon connection and allow the exact website origin.

## Dedicated judge host

Do not deploy the Docker-controlling judge as a regular Render web service or Vercel function. Provision a dedicated Linux VM with at least 2 vCPUs, 4 GiB RAM and sufficient storage; increase capacity based on measured workloads. Install Docker Engine and Compose, install and register gVisor runsc using the official guide: https://gvisor.dev/docs/user_guide/quick_start/docker/. Confirm `docker info` lists runsc. Apply all security controls in docs/SECURITY.md; do not share this host with the API.

1. Clone the repository at the tested commit. Review and pin trusted execution-image digests before accepting arbitrary submissions.
2. Build the four images: `bash infrastructure/scripts/build-execution-images.sh`.
3. Run fixture tests under gVisor before connecting to production: `RTC_SANDBOX_TEST=true RTC_TEST_RUNTIME=runsc mvn -B -f judge-service/pom.xml verify`. Database tests are disabled unless RTC_QUEUE_TEST=true and a disposable database is configured. Never set them against production.
4. In Neon create a restricted SQL LOGIN role rtc_judge (not a member of neon_superuser or any owner role), grant connect on the intended database, then execute infrastructure/scripts/prepare-judge-role.sql as database owner after Flyway migrations. Use a separate strong password.
5. Create a private file .env.judge (chmod 600). Set the keys below. Do not commit it.
6. Start with `docker compose --env-file .env.judge -f docker-compose.judge.yml up -d --build`. On this dedicated host only, the trusted worker controls the Docker socket. User programs never receive this socket.
7. Install the reaper timer with the repository checked out under /opt/roadtocode: copy infrastructure/scripts/rtc-reaper.{service,timer} to /etc/systemd/system/, then systemctl daemon-reload and systemctl enable --now rtc-reaper.timer. Confirm it runs and cleans only stale labeled execution containers.
8. Verify logs with docker compose --env-file .env.judge -f docker-compose.judge.yml logs --tail=50 judge. On a staging database, submit a correct solution, a wrong solution and a custom run through the web UI; check final status, counts and private-data protection. Inspect queue aggregates using infrastructure/scripts/queue-status.sql.

| Runner environment key | Value |
| --- | --- |
| JUDGE_DATABASE_URL | jdbc:postgresql://DIRECT_NEON_HOST/neondb?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory&channelBinding=require |
| JUDGE_DATABASE_USER | rtc_judge |
| JUDGE_DATABASE_PASSWORD | Restricted role password from Neon |
| DOCKER_GID | Numeric group ID of /var/run/docker.sock (stat -c %g /var/run/docker.sock) |

The standalone worker can also be packaged with mvn -B -f judge-service/pom.xml package and run with java -jar judge-service/target/judge.jar on that same dedicated host.

## Local gateway and monitoring

Use `docker compose --profile gateway --profile monitoring up -d --build`. The optional gateway listens only on localhost:8081 and Prometheus on localhost:9090. Blackbox exporter monitors frontend and backend health; the alert rule is visible in Prometheus but notifications require an Alertmanager integration. Never publish the monitoring interface unauthenticated. These local monitoring targets do not automatically monitor Vercel, Render or the external runner. Configure separate hosted monitoring and alerts for production.

## Rollback

Stop the dedicated worker with docker compose --env-file .env.judge -f docker-compose.judge.yml down. In-flight jobs recover through expiring leases when a compatible worker returns; no database deletion is needed. Redeploy the previous known-good application commit if necessary. Preserve the imported production problems and submissions.

After deploying the updated backend, confirm Flyway V4 has created judge_heartbeat before applying the judge grants. The public /api/judge/status endpoint reports recent worker contact and queue counts. A false workerRecentlySeen is expected until the dedicated worker connects. The API continues to store queued submissions. The judge CI runs cross-service tests only on disposable PostgreSQL; verify the actual gVisor runtime separately.

## Free browser practice

Deploy the latest backend and frontend to distribute the browser runtime assets and isolation headers. No execution API credentials are necessary. See [browser execution](BROWSER_EXECUTION.md). The independent judge host is optional for practice but necessary for verified submissions.

For the `road_to_code` deployment, confirm both hosting projects are linked to that repository. Set Render CORS_ORIGINS to the actual Vercel production URL (retain any other approved origins separated by commas). VITE_API_URL must be the Render HTTPS origin. Never put database credentials or JWT secrets on Vercel.

## Native input upgrade

Deploy the API before the frontend. Flyway V6 adds input_format to submissions, preserving all older rows with the default format. Before starting the independent worker, apply the current restricted role grants, rebuild its language images (including the JavaScript readline preload), and rebuild the worker image. The updated worker must be running for private evaluation. See [browser execution](BROWSER_EXECUTION.md).
