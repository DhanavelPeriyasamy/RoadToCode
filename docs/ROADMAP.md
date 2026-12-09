# Engineering milestones

- [x] Repository structure, responsive branding, authentication and administrator screens.
- [x] Spring Boot REST API, PostgreSQL migrations, transactional submission queue and contest scoring.
- [x] Production problem bank imported independently into Neon; private cases excluded from source control.
- [x] Judge compiler, executor, sandbox, evaluator and fenced queue worker implementation.
- [x] Four language execution images and automated fixture tests.
- [x] Dedicated runner Compose, cleanup timer, restricted database grants and availability monitoring configuration.
- [ ] Verify CI for the judge implementation and complete gVisor staging-host tests.
- [ ] Provision dedicated Linux execution host, review image digests and harden security.
- [ ] Deploy the worker with its restricted Neon role; verify public end-to-end verdicts.
- [ ] Independent security review, rate limiting at the edge, load testing and measured peak memory telemetry.
- [ ] Optional: autoscaling, per-problem limits, custom starter templates, richer editor diagnostics.
