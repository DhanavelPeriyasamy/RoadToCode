-- Run via trusted database administration connection; only aggregates, no code or private cases.
SELECT state, count(*) AS jobs, min(created_at) AS oldest
FROM judge_jobs GROUP BY state ORDER BY state;
SELECT count(*) AS expired_leases FROM judge_jobs
WHERE state='PROCESSING' AND lease_until<now();
