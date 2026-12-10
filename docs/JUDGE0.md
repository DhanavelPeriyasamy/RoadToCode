# Hosted Judge0 execution on Render

RoadToCode can process its existing PostgreSQL queue from the Spring Boot backend using Judge0 CE through RapidAPI. The backend sends source code and individual execution inputs to the provider; it compares returned stdout against expected answers locally. Expected answers, database credentials and account details are not sent to Judge0. The provider necessarily receives hidden test inputs and submitted source; review its retention and privacy terms before enabling this mode. Full submissions expose only verdicts, aggregate counts and measured time/memory; only custom runs return output and diagnostic text to the owner.

## Configure the existing Render web service

Subscribe to the [Judge0 CE API](https://rapidapi.com/judge0-official/api/judge0-ce/pricing) and review current prices, plan quotas and overage rules. The Basic listing may be metered, not free. Obtain your application's X-RapidAPI-Key from its API playground. Do not commit or share it.

Add these environment variables to the existing backend service, not Vercel:

| Key | Value |
|---|---|
| JUDGE0_ENABLED | true |
| JUDGE0_API_KEY | Your private X-RapidAPI-Key |
| JUDGE0_DAILY_CASE_LIMIT | 100 (or a deliberately chosen higher limit) |

The API host and HTTPS endpoint are fixed to judge0-ce.p.rapidapi.com in code. No other host setting is needed. Optional environment overrides JUDGE0_JAVA_ID (62), JUDGE0_PYTHON_ID (71), JUDGE0_CPP_ID (54), JUDGE0_JAVASCRIPT_ID (63) select Judge0 language IDs. These defaults follow the documented CE language list; they may be older than the independent judge's compiler versions. Check the subscribed provider's GET /languages endpoint before changing IDs. The worker verifies that the IDs exist and correspond to the intended language names. Java solutions use class Main. The request uses fixed CPU/wall/memory/process/file bounds and requests disabled network access; actual isolation and execution limits depend on the provider.

Deploy the latest main commit on Render. Flyway applies V5, which adds a UTC-day reservation table. The scheduled worker runs only if enabled. It verifies the provider language list before claiming jobs. Existing queued jobs become eligible automatically; do not enable until you accept the cost of processing the backlog. Do not start the independent Docker worker simultaneously unless you intentionally want both evaluation modes consuming the shared queue.

A full 25-case submission can create up to 25 paid remote executions, with early stop on the first failing case. A custom run creates one. The daily reservation limit is global across hosted workers, conservatively reserves all cases for a job before sending it and does not refund unused reservations. Range 100–100000; the default in code is 250. This is a limit on reserved submission creations, not a billing guarantee; polling, bandwidth, provider fees, work spanning midnight or other clients using the key are outside it. Configure provider-side spending controls too. If the budget is exhausted, jobs remain queued. On an uncertain provider failure, the current job becomes INTERNAL_ERROR rather than immediately repeating a potentially billed POST. Interrupted workers can reclaim jobs via the shared lease policy, with additional reservations. Provider health is rechecked after a short cooldown.

## Verify

1. Open /actuator/health and /api/judge/status on Render. A recent worker heartbeat indicates connectivity, not guaranteed successful evaluation.
2. Log in on RoadToCode and open the Even or Odd problem. Use a correct program matching the stated JSON input/output; try Run code with one public input first.
3. Confirm COMPLETED and the returned stdout in submission history. Submit and check the correct aggregate verdict.
4. Inspect Render logs for sanitized Hosted evaluation finished messages. If the provider is unavailable, check API key, subscription, quota and language IDs.
5. Free Render web instances may sleep while idle. The worker runs only while the backend is awake; a continuously available backend is needed for unattended queue draining.

Disable with JUDGE0_ENABLED=false and redeploy. The standalone gVisor worker remains available as an alternative. Tests use a local HTTP fixture and disposable PostgreSQL, never the paid API or production database. Real hosted verification requires the user's own key.

References: [Judge0 CE API](https://ce.judge0.com/docs), [RapidAPI pricing](https://rapidapi.com/judge0-official/api/judge0-ce/pricing).
