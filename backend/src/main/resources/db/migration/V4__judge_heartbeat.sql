CREATE TABLE judge_heartbeat (id integer PRIMARY KEY CHECK (id=1), last_seen timestamptz);
INSERT INTO judge_heartbeat(id,last_seen) VALUES(1,NULL);
