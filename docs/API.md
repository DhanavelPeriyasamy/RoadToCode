# REST API contracts

Base path: /api. JSON requests and responses. Private routes use Authorization: Bearer <access token>. Public responses exclude password hashes, emails and hidden test cases. Authentication failures return 401; unauthorized roles return 403. Validation errors return 400; conflicts return 409.

| Method | Path | Access |
| --- | --- | --- |
| GET | /health | Public |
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

Submission requests require problemId, language and sourceCode. Custom runs also require input. A valid request returns HTTP 202 with an id and QUEUED status. The worker integration is required to produce evaluation results.

Contest registration closes when the contest starts; submissions require an active contest, registration and problem membership. Scores count accepted solutions once per problem, with elapsed minutes and username as tie-breakers.

Limits: 500 active problems, 100 recent submissions, 100 contests, 100 rankings and 100 discussions per response. Further pagination can be added as the library grows.
