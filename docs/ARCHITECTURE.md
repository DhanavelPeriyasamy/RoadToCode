# RoadToCode architecture

React and TypeScript provide the web application. The frontend API client manages short-lived bearer sessions and automatic refresh. Spring Boot provides REST controllers, validated DTOs, service-layer business rules, Spring Security and parameterized JDBC repositories.

PostgreSQL is the authoritative store. Flyway controls schema migrations. Submissions and their judge jobs are persisted together in a single transaction. A separate execution worker will claim jobs and persist results. The API deliberately does not invoke compilers or execute source code.

Docker Compose connects the frontend, API and database on a private network. Only local frontend and backend ports are bound. Production deployment separates web/API infrastructure from hardened evaluation hosts and restricts database access by role.
