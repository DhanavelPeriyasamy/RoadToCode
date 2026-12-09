CREATE TABLE users (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 username varchar(24) NOT NULL UNIQUE CHECK (username ~ '^[a-z0-9_]{3,24}$'),
 email varchar(254) NOT NULL UNIQUE,
 password_hash varchar(100) NOT NULL,
 role varchar(10) NOT NULL DEFAULT 'USER' CHECK(role IN ('USER','ADMIN')),
 bio varchar(250) NOT NULL DEFAULT '',
 created_at timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE refresh_tokens (
 token_hash char(64) PRIMARY KEY, user_id bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 expires_at timestamptz NOT NULL
);
CREATE INDEX refresh_user_idx ON refresh_tokens(user_id);
CREATE TABLE problems (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 slug varchar(100) NOT NULL UNIQUE, title varchar(100) NOT NULL,
 description text NOT NULL, difficulty varchar(10) NOT NULL CHECK (difficulty IN ('Easy','Medium','Hard')),
 tags text[] NOT NULL DEFAULT '{}', constraints text[] NOT NULL DEFAULT '{}',
 active boolean NOT NULL DEFAULT true, created_at timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE test_cases (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, problem_id bigint NOT NULL REFERENCES problems(id),
 input text NOT NULL, expected_output text NOT NULL, explanation text NOT NULL DEFAULT '',
 hidden boolean NOT NULL DEFAULT true
);
CREATE INDEX test_problem_idx ON test_cases(problem_id,id);
CREATE TABLE bookmarks (
 user_id bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE, problem_id bigint NOT NULL REFERENCES problems(id),
 PRIMARY KEY(user_id,problem_id)
);
CREATE TABLE contests (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, name varchar(120) NOT NULL, description text NOT NULL,
 starts_at timestamptz NOT NULL, duration integer NOT NULL CHECK(duration BETWEEN 1 AND 1440)
);
CREATE TABLE contest_problems (
 contest_id bigint NOT NULL REFERENCES contests(id), problem_id bigint NOT NULL REFERENCES problems(id),
 points integer NOT NULL CHECK(points > 0), PRIMARY KEY(contest_id,problem_id)
);
CREATE TABLE contest_participants (
 contest_id bigint NOT NULL REFERENCES contests(id), user_id bigint NOT NULL REFERENCES users(id),
 registered_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY(contest_id,user_id)
);
CREATE TABLE submissions (
 id uuid PRIMARY KEY, user_id bigint NOT NULL REFERENCES users(id), problem_id bigint NOT NULL REFERENCES problems(id),
 contest_id bigint REFERENCES contests(id), language varchar(16) NOT NULL CHECK(language IN ('java','python','cpp','javascript')),
 code text NOT NULL, mode varchar(12) NOT NULL CHECK(mode IN ('SUBMIT','RUN')),
 custom_input text, status varchar(32) NOT NULL DEFAULT 'QUEUED' CHECK(status IN ('QUEUED','PROCESSING','ACCEPTED','WRONG_ANSWER','COMPILATION_ERROR','RUNTIME_ERROR','TIME_LIMIT_EXCEEDED','MEMORY_LIMIT_EXCEEDED','OUTPUT_LIMIT_EXCEEDED','INTERNAL_ERROR','COMPLETED')),
 runtime_ms bigint CHECK(runtime_ms >= 0), memory_kb bigint CHECK(memory_kb >= 0),
 passed_count integer CHECK(passed_count >= 0), total_count integer CHECK(total_count >= 0),
 output text, created_at timestamptz NOT NULL DEFAULT now(), finished_at timestamptz
);
CREATE INDEX submission_user_idx ON submissions(user_id,created_at DESC);
CREATE INDEX submission_score_idx ON submissions(contest_id,user_id,problem_id,status);
CREATE TABLE judge_jobs (
 submission_id uuid PRIMARY KEY REFERENCES submissions(id) ON DELETE CASCADE,
 state varchar(16) NOT NULL DEFAULT 'QUEUED' CHECK(state IN ('QUEUED','PROCESSING','DONE','FAILED')),
 attempts integer NOT NULL DEFAULT 0, lease_until timestamptz, created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX judge_queue_idx ON judge_jobs(state,created_at);
CREATE TABLE submission_results (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, submission_id uuid NOT NULL REFERENCES submissions(id) ON DELETE CASCADE,
 test_case_id bigint NOT NULL REFERENCES test_cases(id), verdict varchar(32) NOT NULL,
 runtime_ms bigint, memory_kb bigint, UNIQUE(submission_id,test_case_id)
);
CREATE TABLE discussions (
 id uuid PRIMARY KEY, user_id bigint NOT NULL REFERENCES users(id), title varchar(100) NOT NULL,
 body varchar(2000) NOT NULL, created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX discussion_date_idx ON discussions(created_at DESC);
