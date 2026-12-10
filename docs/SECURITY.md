# Execution security

Every submission is untrusted. The database worker refuses to start without the registered gVisor runsc runtime and prebuilt images. The runc option exists only in fixture tests on ephemeral CI runners, not in the database worker entrypoint. Docker isolation alone is not considered a sufficient boundary for public multi-tenant code execution.

Each compilation and case uses a fresh non-root container with no network, no host bind mounts, no credentials, all capabilities dropped, no-new-privileges, read-only root filesystem, private bounded writable tmpfs, CPU, memory, PID, file-size and output bounds. Container removal is attempted on every outcome; a dedicated host timer reaps orphaned containers. The worker process is trusted and controls Docker. Its Docker socket access is root-equivalent on the execution VM; never mount it into the frontend or backend. A dedicated VM is required, with no other workloads, secrets or access to private infrastructure. Use a hardened host, patched kernel, Docker and gVisor, firewall, restricted SSH, and restrict egress to required database and operational destinations. Pin and review base image digests before public exposure; image tags in this repository must be updated and audited.

Only the trusted worker receives the judge database role. Use TLS hostname verification, a least-privilege SQL role, and no owner/admin membership. The worker never sends expected outputs to user programs, never returns private-case stdout/stderr to clients, and logs neither source nor case data. The public problem API excludes hidden cases. Do not publish the problem bank PDF or private evaluation cases to GitHub.

Residual risks: isolation failures, resource-exhaustion attacks, compromised compiler/runtime images, database role compromise and malicious browser-rendered content require ongoing review. CI exercises functional execution under runc with trusted fixtures; this does not establish the security of a real gVisor host. Run the fixture suite under runsc on the dedicated staging host, audit resource limits and cleanup, and obtain an independent security assessment before opening submissions to the public. Do not disable sandboxing to make deployment work.

References: https://gvisor.dev/docs/user_guide/quick_start/docker/ and https://docs.docker.com/engine/containers/run/.

## Hosted Judge0 mode

The hosted adapter delegates compilation and isolation to Judge0. It requests fixed resource limits and disabled network, never sends expected answers or platform credentials, and hides full submission output. Source and execution inputs are disclosed to the provider; verify retention, terms and actual isolation before public use. The API key stays on Render, and a conservative database-backed daily case reservation limit reduces spending exposure. The provider can still charge for requests, overages and polling under its terms. Do not use real credentials or private test data in CI.
