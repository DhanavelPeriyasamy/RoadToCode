# RoadToCode backend

Java 21 / Spring Boot / Spring Security / PostgreSQL / Flyway / Spring JDBC.

## Local configuration

Set DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD, JWT_SECRET (32 or more random bytes) and CORS_ORIGINS before starting the application. DATABASE_URL defaults to jdbc:postgresql://localhost:5432/roadtocode. See ../.env.example for the full-stack configuration.

Run mvn spring-boot:run from this directory. Run mvn verify with an isolated database for integration tests. The Docker Compose stack provides the database and required environment variables.

## Modules

Controllers expose REST contracts; services enforce business rules and transactions; repositories use parameterized SQL; DTOs enforce request validation; Spring Security verifies JWT access tokens and administrator permissions. Refresh credentials are hashed before persistence. Flyway owns database migrations.

The API saves a submission and its judge job in a single transaction. Public cases include native input and display output; private cases are accessible only to authorized administrators and the restricted judge worker. GET /api/solved returns the account's completed problems. The independent execution worker is not part of the API process. No endpoint executes arbitrary code or allows participants to assign verdicts.

See ../docs/API.md and ../docs/DATABASE.md for detailed contracts and schema.
