# Security policy

Report vulnerabilities privately to the repository owner through GitHub Security Advisories or the maintainer's contact channel. Do not post exploitable details or private evaluation data publicly before remediation.

RoadToCode includes a separate judge implementation. Public execution is not approved solely by the existence of this code or passing fixture tests. Use the dedicated hardened runner design, gVisor, least-privilege credentials, operational monitoring and independent review described in [docs/SECURITY.md](docs/SECURITY.md). Never execute arbitrary submissions on the API server.
