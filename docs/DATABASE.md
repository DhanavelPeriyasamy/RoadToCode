# PostgreSQL schema

Flyway migrations in backend/src/main/resources/db/migration create the schema and initialize the public practice library.

- users, refresh_tokens: identities, credential hashes and session rotation.
- problems, test_cases, bookmarks: practice content, private tests and saved challenges.
- contests, contest_problems, contest_participants: schedule, points and registration.
- submissions, judge_jobs, submission_results, queue_control, judge_heartbeat: persistent queue, ownership, verdicts, worker state and capacity synchronization.
- discussions: authenticated community posts.

Foreign keys and uniqueness constraints protect relationships. Submission creation and queue insertion are atomic. The service locks the queue capacity row before admitting work. Hidden test cases are not exposed in public problem responses. No public endpoint can set a verdict. The judge worker implements renewable leases, attempt fencing, bounded retries and atomic result transactions using a separately scoped database identity. Historical problem IDs remain stable; the active library is ordered by ID and displayed with consecutive positions. The production library has 100 active problems and 2,500 imported cases; the earlier ten are archived. Private cases are not stored in the public repository.

Global rankings aggregate distinct accepted problems; contest rankings aggregate each participant's first accepted submission per contest problem.

Create a non-owner LOGIN role for the worker and apply infrastructure/scripts/prepare-judge-role.sql. This grants only queue and verdict access; the worker cannot modify accounts, problems or case contents. Do not run CI tests on production.

V4 creates a singleton judge heartbeat row. A worker updates its timestamp every 20 seconds during idle polling or active leases; /api/judge/status reports whether contact occurred within 90 seconds. Reapply the restricted-role grants after this migration before starting the updated judge.

V5 is retained unchanged for Flyway migration compatibility. Its historical accounting table is unused by the current application. Browser practice does not write submission or evaluation records; verified submissions use the independent worker queue.

V6 records input_format per submission. JSON is the legacy storage/transport contract; TYPED_VALUE and TYPED_TUPLE encode native line-oriented input at execution time. The original test-case values are unchanged. Solved status derives from accepted submissions with complete case counts, never from browser results.
