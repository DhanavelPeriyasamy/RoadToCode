# Contributing

Use a feature branch and pull request. Include focused tests, documentation and a clear description of the change. Never commit secrets, private evaluation cases, credentials or personal data.

- Frontend: npm --prefix frontend install, npm --prefix frontend test, npm run build.
- Backend: mvn -B -f backend/pom.xml verify with a disposable PostgreSQL instance.
- Judge: mvn -B -f judge-service/pom.xml verify. The Docker fixture tests require the four locally built execution images and RTC_SANDBOX_TEST=true. Use RTC_TEST_RUNTIME=runsc on the dedicated runner; plain runc is for trusted fixtures on ephemeral CI only.
- Do not run integration tests against production Neon. Use a disposable PostgreSQL database or a separate development branch.
- Review security-sensitive execution changes against docs/SECURITY.md. No untrusted shell interpolation, host mounts or access to credentials in execution containers.
