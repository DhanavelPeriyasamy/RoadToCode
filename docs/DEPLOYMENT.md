# Deployment

## Local stack

Copy .env.example to .env. Set POSTGRES_PASSWORD and JWT_SECRET (at least 32 random bytes). Optional ADMIN_EMAIL, ADMIN_USERNAME and ADMIN_PASSWORD create an administrator. Run docker compose up --build from the repository root.

Frontend: localhost:5173. Backend health: localhost:8080/actuator/health. PostgreSQL is not published externally.

## Hosted services

Deploy PostgreSQL and the Java backend to infrastructure that supports persistent databases and Java containers. Configure DATABASE_URL (JDBC PostgreSQL URL), DATABASE_USER, DATABASE_PASSWORD, JWT_SECRET and CORS_ORIGINS. PORT is optional. Use TLS and restrict access to the database.

Vercel serves the frontend only. Set VITE_API_URL to the deployed backend HTTPS origin, then redeploy the frontend. CORS_ORIGINS must list the exact frontend origins, separated by commas. Do not expose JWT_SECRET or database credentials as frontend variables.

The execution worker is a separate deployment and is not enabled in the Compose stack. Queue entries remain pending until an isolated worker is connected.
