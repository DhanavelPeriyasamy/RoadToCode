# Deployment

## Local stack

Copy .env.example to .env. Set POSTGRES_PASSWORD and JWT_SECRET (at least 32 random bytes). Optional ADMIN_EMAIL, ADMIN_USERNAME and ADMIN_PASSWORD create an administrator. Run docker compose up --build from the repository root.

Frontend: localhost:5173. Backend health: localhost:8080/actuator/health. PostgreSQL is not published externally.

## Hosted services

Deploy PostgreSQL and the Java backend to infrastructure that supports persistent databases and Java containers. Configure DATABASE_URL (JDBC PostgreSQL URL), DATABASE_USER, DATABASE_PASSWORD, JWT_SECRET and CORS_ORIGINS. PORT is optional. Use TLS and restrict access to the database.

Vercel serves the frontend only. Set VITE_API_URL to the deployed backend HTTPS origin, then redeploy the frontend. CORS_ORIGINS must list the exact frontend origins, separated by commas. Do not expose JWT_SECRET or database credentials as frontend variables.

The execution worker is a separate deployment and is not enabled in the Compose stack. Queue entries remain pending until an isolated worker is connected.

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
