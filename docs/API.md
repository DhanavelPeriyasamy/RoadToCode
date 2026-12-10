# REST API contracts

Base path: /api. JSON requests and responses. Private routes use Authorization: Bearer <access token>. Public responses exclude password hashes, emails and hidden test cases. Authentication failures return 401; unauthorized roles return 403. Validation errors return 400; conflicts return 409.

| Method | Path | Access |
| --- | --- | --- |
| GET | /health | Public |
| GET | /judge/status | Public aggregate worker connectivity and queue counts |
| POST | /auth/register | Public |
| POST | /auth/login | Public |
| POST | /auth/refresh | Public, valid refresh token |
| POST | /auth/logout | Public, refresh token revocation |
| GET/PUT | /auth/me | Account |
| GET | /users/{username} | Public |
| GET | /problems | Public |
| GET | /problems/{slug} | Public |
| GET | /bookmarks | Account |
| PUT/DELETE | /bookmarks/{slug} | Account |
| POST | /submissions | Account |
| POST | /code/run | Account |
| GET | /submissions/me | Account |
| GET | /submissions/{id} | Owner |
| GET | /contests | Public |
| GET | /contests/{id} | Public |
| GET | /registrations | Account |
| POST/DELETE | /contests/{id}/register | Account |
| POST | /contests/{id}/submit | Registered participant |
| GET | /contests/{id}/leaderboard | Public |
| GET | /leaderboard | Public |
| GET | /analytics/me | Account |
| GET | /discussions | Public |
| POST | /discussions | Account |
| POST | /admin/problems | Administrator |
| PUT/DELETE | /admin/problems/{id} | Administrator |
| GET/POST | /admin/problems/{id}/test-cases | Administrator |
| POST | /admin/contests | Administrator |

Registration requires username, email and password. Login requires email and password. Both return accessToken, refreshToken and profile. Refresh accepts refreshToken and rotates it.

Submission requests require problemId, language and sourceCode. Custom runs also require input. A valid request returns HTTP 202 with an id and QUEUED status. The separate judge worker produces PROCESSING and terminal verdicts. Poll the owner-scoped submission endpoint. Terminal statuses include ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, RUNTIME_ERROR, TIME_LIMIT_EXCEEDED, MEMORY_LIMIT_EXCEEDED, OUTPUT_LIMIT_EXCEEDED, INTERNAL_ERROR and COMPLETED (custom run). Private case contents and stdout are not returned for full submissions. Evaluation stops after the first failed case, so passedCount counts successful cases before that failure. Runtime is wall-clock measurement including sandbox startup; memoryKb is null until peak memory measurement is implemented.

Contest registration closes when the contest starts; submissions require an active contest, registration and problem membership. Scores count accepted solutions once per problem, with elapsed minutes and username as tie-breakers.

Limits: 500 active problems, 100 recent submissions, 100 contests, 100 rankings and 100 discussions per response. Further pagination can be added as the library grows.

Judge status returns workerRecentlySeen, queued and processing. A recent heartbeat indicates worker contact within 90 seconds. It is not a guarantee of successful execution. Problem creation accepts up to 100 cases and requires at least one public and one private case; additional cases are bounded transactionally.

## Native practice inputs and solved history

Public Example objects include practiceInput and practiceOutput. For imported structured cases, the values contain the native input representation and display output. An optional inputFormat field in POST /api/submissions accepts TYPED or JSON; omission preserves the legacy format. The worker resolves the stored per-submission format to the corresponding execution input. GET /api/solved returns authenticated users' distinct solved problem slugs from all accepted, fully evaluated submissions. It exposes no private case details.
