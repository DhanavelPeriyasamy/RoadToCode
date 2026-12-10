package com.codearena.judge;
import com.codearena.judge.model.Models.*;
import com.codearena.judge.worker.QueueRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfEnvironmentVariable(named="RTC_QUEUE_TEST",matches="true")
class QueueIntegrationTest {
 private String url=System.getenv("RTC_TEST_DB_URL"),user=System.getenv("RTC_TEST_DB_USER"),password=System.getenv("RTC_TEST_DB_PASSWORD");
 private QueueRepository repo=new QueueRepository(url,System.getenv().getOrDefault("RTC_JUDGE_TEST_USER",user),System.getenv().getOrDefault("RTC_JUDGE_TEST_PASSWORD",password));
 private Connection connection()throws SQLException{return DriverManager.getConnection(url,user,password);}
 private void sql(String sql,Object... values)throws SQLException{try(Connection c=connection();PreparedStatement s=c.prepareStatement(sql)){for(int i=0;i<values.length;i++)s.setObject(i+1,values[i]);s.executeUpdate();}}
 private Object value(String sql,Object... values)throws SQLException{try(Connection c=connection();PreparedStatement s=c.prepareStatement(sql)){for(int i=0;i<values.length;i++)s.setObject(i+1,values[i]);try(ResultSet r=s.executeQuery()){assertTrue(r.next());return r.getObject(1);}}}
 @Test void leaseFencingAndAtomicResult()throws Exception{
  String name="judge_"+UUID.randomUUID().toString().substring(0,8);
  long uid=((Number)value("INSERT INTO users(username,email,password_hash) VALUES(?,?,?) RETURNING id",name,name+"@example.test","fixture")).longValue();
  long pid=((Number)value("SELECT id FROM problems WHERE slug='pair-sum'")).longValue();
  UUID id=UUID.randomUUID();
  sql("INSERT INTO submissions(id,user_id,problem_id,language,code,mode) VALUES(?,?,?,'python','print(1)','SUBMIT')",id,uid,pid);
  sql("INSERT INTO judge_jobs(submission_id) VALUES(?)",id);
  Job first=repo.claim().orElseThrow();assertEquals(id,first.id());assertEquals(1,first.attempt());assertTrue(repo.claim().isEmpty());
  assertTrue(repo.renew(first));sql("UPDATE judge_jobs SET lease_until=now()-interval '1 second' WHERE submission_id=?",id);
  Job second=repo.claim().orElseThrow();assertEquals(2,second.attempt());assertFalse(repo.renew(first));
  long caseId=repo.tests(second).getFirst().id();
  Evaluation e=new Evaluation(Verdict.WRONG_ANSWER,42,0,2,null,List.of(new CaseResult(caseId,Verdict.WRONG_ANSWER,42)));
  assertFalse(repo.finish(first,e));assertTrue(repo.finish(second,e));
  assertEquals("WRONG_ANSWER",value("SELECT status FROM submissions WHERE id=?",id));assertEquals("DONE",value("SELECT state FROM judge_jobs WHERE submission_id=?",id));assertEquals(1L,value("SELECT count(*) FROM submission_results WHERE submission_id=?",id));
  assertFalse(repo.finish(second,e));
 }
 @Test void retriesAreBounded()throws Exception{
  String name="judge_"+UUID.randomUUID().toString().substring(0,8);
  long uid=((Number)value("INSERT INTO users(username,email,password_hash) VALUES(?,?,?) RETURNING id",name,name+"@example.test","fixture")).longValue();
  long pid=((Number)value("SELECT id FROM problems WHERE slug='pair-sum'")).longValue();UUID id=UUID.randomUUID();
  sql("INSERT INTO submissions(id,user_id,problem_id,language,code,mode) VALUES(?,?,?,'python','print(1)','SUBMIT')",id,uid,pid);sql("INSERT INTO judge_jobs(submission_id) VALUES(?)",id);
  for(int i=1;i<=3;i++){Job job=repo.claim().orElseThrow();assertEquals(i,job.attempt());repo.retry(job);}
  assertEquals("FAILED",value("SELECT state FROM judge_jobs WHERE submission_id=?",id));assertEquals("INTERNAL_ERROR",value("SELECT status FROM submissions WHERE id=?",id));assertTrue(repo.claim().isEmpty());
 }
}
