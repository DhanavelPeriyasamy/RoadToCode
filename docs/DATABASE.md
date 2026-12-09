# PostgreSQL schema

Flyway migrations in backend/src/main/resources/db/migration create the schema and initialize the public practice library.

- users, refresh_tokens: identities, credential hashes and session rotation.
- problems, test_cases, bookmarks: practice content, private tests and saved challenges.
- contests, contest_problems, contest_participants: schedule, points and registration.
- submissions, judge_jobs, submission_results, queue_control: persistent queue, ownership, verdicts, worker state and capacity synchronization.
- discussions: authenticated community posts.

Foreign keys and uniqueness constraints protect relationships. Submission creation and queue insertion are atomic. The service locks the queue capacity row before admitting work. Hidden test cases are not exposed in public problem responses. No public endpoint can set a verdict. The judge worker must implement lease, recovery and verdict transactions using a separately scoped database identity.

Global rankings aggregate distinct accepted problems; contest rankings aggregate each participant's first accepted submission per contest problem.
