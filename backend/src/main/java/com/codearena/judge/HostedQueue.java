package com.codearena.judge;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;
import java.sql.Types;
import java.util.*;
import static com.codearena.judge.HostedModels.*;

final class HostedQueue {
 private final JdbcClient db;private final TransactionTemplate tx;
 HostedQueue(JdbcClient db,TransactionTemplate tx){this.db=db;this.tx=tx;}
 void heartbeat(){db.sql("UPDATE judge_heartbeat SET last_seen=now() WHERE id=1").update();}
 void disconnected(){/* Do not erase a heartbeat that might belong to a different worker. */}
 Optional<Job> claim(){return tx.execute(status->{
  db.sql("""
   WITH exhausted AS (UPDATE judge_jobs SET state='FAILED',lease_until=NULL WHERE state='PROCESSING' AND lease_until<=now() AND attempts>=3 RETURNING submission_id)
   UPDATE submissions SET status='INTERNAL_ERROR',finished_at=now(),output=NULL WHERE id IN (SELECT submission_id FROM exhausted)
   """).update();
  var next=db.sql("""
   WITH next AS (SELECT submission_id FROM judge_jobs WHERE attempts<3 AND (state='QUEUED' OR (state='PROCESSING' AND lease_until<=now())) ORDER BY created_at,submission_id FOR UPDATE SKIP LOCKED LIMIT 1)
   UPDATE judge_jobs j SET state='PROCESSING',attempts=j.attempts+1,lease_until=now()+interval '2 minutes' FROM next WHERE j.submission_id=next.submission_id RETURNING j.submission_id,j.attempts
   """).query((r,n)->new AbstractMap.SimpleImmutableEntry<>(r.getObject(1,UUID.class),r.getInt(2))).optional();
  if(next.isEmpty())return Optional.empty();UUID id=next.get().getKey();int attempt=next.get().getValue();
  db.sql("UPDATE submissions SET status='PROCESSING' WHERE id=?").param(id).update();
  return Optional.of(db.sql("SELECT problem_id,language,code,mode,custom_input FROM submissions WHERE id=?").param(id).query((r,n)->new Job(id,attempt,r.getLong(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5))).single());
 });}
 boolean renew(Job job){return db.sql("UPDATE judge_jobs SET lease_until=now()+interval '2 minutes' WHERE submission_id=? AND attempts=? AND state='PROCESSING' AND lease_until>now()").params(job.id(),job.attempt()).update()==1;}
 List<Test> tests(Job job){return db.sql("SELECT id,input,expected_output FROM test_cases WHERE problem_id=? ORDER BY id LIMIT 101").param(job.problemId()).query((r,n)->new Test(r.getLong(1),r.getString(2),r.getString(3))).list();}
 // Reserve the entire worst-case cost before sending any inputs. Reservations are not refunded:
 // an interrupted network call may still be charged by the provider.
 boolean reserve(int count,int dailyLimit){
  return tx.execute(s->{
   db.sql("INSERT INTO hosted_judge_usage(day,submissions) VALUES((now() AT TIME ZONE 'UTC')::date,0) ON CONFLICT DO NOTHING").update();
   return db.sql("UPDATE hosted_judge_usage SET submissions=submissions+? WHERE day=(now() AT TIME ZONE 'UTC')::date AND submissions+?<=?").params(count,count,dailyLimit).update()==1;
  });
 }
 boolean finish(Job job,Evaluation e){return Boolean.TRUE.equals(tx.execute(status->{
  if(db.sql("UPDATE judge_jobs SET state=?,lease_until=NULL WHERE submission_id=? AND attempts=? AND state='PROCESSING' AND lease_until>now()").params(e.verdict()==Verdict.INTERNAL_ERROR?"FAILED":"DONE",job.id(),job.attempt()).update()!=1)return false;
  for(CaseResult r:e.cases())db.sql("INSERT INTO submission_results(submission_id,test_case_id,verdict,runtime_ms,memory_kb) VALUES(:sid,:tid,:v,:runtime,:memory)").param("sid",job.id()).param("tid",r.id()).param("v",r.verdict().name()).param("runtime",r.runtimeMs(),Types.BIGINT).param("memory",r.memoryKb(),Types.BIGINT).update();
  db.sql("UPDATE submissions SET status=:v,runtime_ms=:runtime,memory_kb=:memory,passed_count=:passed,total_count=:total,output=:output,finished_at=now() WHERE id=:id")
   .param("v",e.verdict().name()).param("runtime",e.runtimeMs(),Types.BIGINT).param("memory",e.memoryKb(),Types.BIGINT).param("passed",e.passed(),Types.INTEGER).param("total",e.total(),Types.INTEGER).param("output",job.mode().equals("RUN")?e.output():null,Types.VARCHAR).param("id",job.id()).update();
  return true;
 }));}
 void release(Job job){tx.executeWithoutResult(status->{
  if(db.sql("UPDATE judge_jobs SET state='QUEUED',attempts=attempts-1,lease_until=NULL WHERE submission_id=? AND attempts=? AND state='PROCESSING' AND lease_until>now()").params(job.id(),job.attempt()).update()==1)
   db.sql("UPDATE submissions SET status='QUEUED' WHERE id=?").param(job.id()).update();
 });}
}
