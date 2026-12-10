CREATE TABLE hosted_judge_usage (
 day date PRIMARY KEY,
 submissions integer NOT NULL CHECK(submissions >= 0)
);
