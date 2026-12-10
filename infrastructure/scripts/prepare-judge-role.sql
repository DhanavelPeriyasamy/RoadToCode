-- Run as database owner after Flyway migrations. Create a LOGIN role named rtc_judge
-- separately using Neon or psql's \password command. Never put passwords in this file.
-- This role must not belong to neon_superuser, database owner or other privileged roles.
GRANT USAGE ON SCHEMA public TO rtc_judge;
GRANT SELECT ON judge_jobs TO rtc_judge;
GRANT UPDATE (state,attempts,lease_until) ON judge_jobs TO rtc_judge;
GRANT SELECT (id,problem_id,language,code,mode,custom_input,input_format) ON submissions TO rtc_judge;
GRANT UPDATE (status,runtime_ms,memory_kb,passed_count,total_count,output,finished_at) ON submissions TO rtc_judge;
GRANT SELECT (id,problem_id,input,expected_output) ON test_cases TO rtc_judge;
GRANT INSERT (submission_id,test_case_id,verdict,runtime_ms) ON submission_results TO rtc_judge;
GRANT USAGE ON SEQUENCE submission_results_id_seq TO rtc_judge;

GRANT SELECT (id) ON judge_heartbeat TO rtc_judge;
GRANT UPDATE (last_seen) ON judge_heartbeat TO rtc_judge;
