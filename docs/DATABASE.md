# Database design

Planned entities: users, problems, test_cases, submissions, submission_results, judge_jobs, tags, problem_tags, contests, contest_problems, contest_participants, contest_scores and user_statistics. Use Flyway migrations, foreign keys, unique constraints and indexes. Never return hidden test cases to clients.
