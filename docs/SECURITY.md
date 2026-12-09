# Execution security design

Treat every submission as untrusted. Use dedicated isolated worker hosts, stronger sandboxing (e.g. gVisor or microVMs), non-root users, no network, read-only root filesystem, bounded temporary storage, CPU/memory/process/output limits and timeouts. Never expose the Docker socket or secrets to submitted code. Validate job ownership, prevent hidden-case leaks, rate-limit requests and test isolation before public execution. Docker alone is insufficient. Execution remains disabled in this application.
