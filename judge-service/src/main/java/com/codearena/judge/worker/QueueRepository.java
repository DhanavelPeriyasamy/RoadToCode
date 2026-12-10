package com.codearena.judge.worker;
import com.codearena.judge.model.Models.*;
import java.sql.*;
import java.util.*;
public final class QueueRepository {
 private final String url,user,password;
 public QueueRepository(String url,String user,String password){this.url=url;this.user=user;this.password=password;}
 private Connection open()throws SQLException{
  Properties props=new Properties();props.setProperty("user",user);props.setProperty("password",password);props.setProperty("connectTimeout","10");props.setProperty("socketTimeout","20");return DriverManager.getConnection(url,props);
 }
 public void heartbeat()throws SQLException{
  try(Connection c=open();PreparedStatement s=c.prepareStatement("UPDATE judge_heartbeat SET last_seen=now() WHERE id=1")){if(s.executeUpdate()!=1)throw new SQLException("Judge heartbeat schema unavailable");}
 }
 public Optional<Job> claim()throws SQLException{
  try(Connection c=open()){c.setAutoCommit(false);try{
   try(PreparedStatement s=c.prepareStatement("""
    WITH exhausted AS (UPDATE judge_jobs SET state='FAILED',lease_until=NULL
     WHERE state='PROCESSING' AND lease_until<=now() AND attempts>=3 RETURNING submission_id)
    UPDATE submissions SET status='INTERNAL_ERROR',finished_at=now(),output=NULL
     WHERE id IN (SELECT submission_id FROM exhausted)
    """)){s.executeUpdate();}
   UUID id;int attempt;
   try(PreparedStatement s=c.prepareStatement("""
    WITH next AS (SELECT submission_id FROM judge_jobs
     WHERE attempts<3 AND (state='QUEUED' OR (state='PROCESSING' AND lease_until<=now()))
     ORDER BY created_at,submission_id FOR UPDATE SKIP LOCKED LIMIT 1)
    UPDATE judge_jobs j SET state='PROCESSING',attempts=j.attempts+1,lease_until=now()+interval '2 minutes'
     FROM next WHERE j.submission_id=next.submission_id RETURNING j.submission_id,j.attempts
    """);ResultSet r=s.executeQuery()){
    if(!r.next()){c.commit();return Optional.empty();}id=r.getObject(1,UUID.class);attempt=r.getInt(2);
   }
   try(PreparedStatement s=c.prepareStatement("UPDATE submissions SET status='PROCESSING' WHERE id=?")){s.setObject(1,id);s.executeUpdate();}
   Job job;
   try(PreparedStatement s=c.prepareStatement("SELECT problem_id,language,code,mode,custom_input,input_format FROM submissions WHERE id=?")){s.setObject(1,id);try(ResultSet r=s.executeQuery()){if(!r.next())throw new SQLException("Missing submission");job=new Job(id,attempt,r.getLong(1),Language.valueOf(r.getString(2)),r.getString(3),r.getString(4),r.getString(5),r.getString(6));}}
   c.commit();return Optional.of(job);
  }catch(Exception e){c.rollback();throw e;}}
 }
 public boolean renew(Job job)throws SQLException{
  try(Connection c=open();PreparedStatement s=c.prepareStatement("UPDATE judge_jobs SET lease_until=now()+interval '2 minutes' WHERE submission_id=? AND state='PROCESSING' AND attempts=? AND lease_until>now()")){s.setObject(1,job.id());s.setInt(2,job.attempt());return s.executeUpdate()==1;}
 }
 public List<Test> tests(Job job)throws SQLException{
  try(Connection c=open();PreparedStatement s=c.prepareStatement("SELECT id,input,expected_output FROM test_cases WHERE problem_id=? ORDER BY id LIMIT 101")){s.setLong(1,job.problemId());try(ResultSet r=s.executeQuery()){List<Test> result=new ArrayList<>();while(r.next())result.add(new Test(r.getLong(1),r.getString(2),r.getString(3)));return List.copyOf(result);}}
 }
 public boolean finish(Job job,Evaluation e)throws SQLException{
  try(Connection c=open()){c.setAutoCommit(false);try{
   try(PreparedStatement s=c.prepareStatement("UPDATE judge_jobs SET state='DONE',lease_until=NULL WHERE submission_id=? AND state='PROCESSING' AND attempts=? AND lease_until>now()")){s.setObject(1,job.id());s.setInt(2,job.attempt());if(s.executeUpdate()!=1){c.rollback();return false;}}
   try(PreparedStatement s=c.prepareStatement("INSERT INTO submission_results(submission_id,test_case_id,verdict,runtime_ms) VALUES(?,?,?,?)")){for(CaseResult r:e.cases()){s.setObject(1,job.id());s.setLong(2,r.id());s.setString(3,r.verdict().name());s.setLong(4,r.runtimeMs());s.addBatch();}s.executeBatch();}
   try(PreparedStatement s=c.prepareStatement("UPDATE submissions SET status=?,runtime_ms=?,memory_kb=NULL,passed_count=?,total_count=?,output=?,finished_at=now() WHERE id=?")){s.setString(1,e.verdict().name());s.setLong(2,e.runtimeMs());s.setObject(3,e.passed(),Types.INTEGER);s.setObject(4,e.total(),Types.INTEGER);s.setString(5,job.mode().equals("RUN")?e.output():null);s.setObject(6,job.id());s.executeUpdate();}
   c.commit();return true;
  }catch(Exception ex){c.rollback();throw ex;}}
 }
 public void retry(Job job)throws SQLException{
  try(Connection c=open()){c.setAutoCommit(false);try{
   boolean terminal=job.attempt()>=3;
   try(PreparedStatement s=c.prepareStatement("UPDATE judge_jobs SET state=?,lease_until=NULL WHERE submission_id=? AND state='PROCESSING' AND attempts=? AND lease_until>now()")){s.setString(1,terminal?"FAILED":"QUEUED");s.setObject(2,job.id());s.setInt(3,job.attempt());if(s.executeUpdate()!=1){c.rollback();return;}}
   try(PreparedStatement s=c.prepareStatement("UPDATE submissions SET status=?,finished_at=CASE WHEN ? THEN now() ELSE NULL END,output=NULL WHERE id=?")){s.setString(1,terminal?"INTERNAL_ERROR":"QUEUED");s.setBoolean(2,terminal);s.setObject(3,job.id());s.executeUpdate();}c.commit();
  }catch(Exception ex){c.rollback();throw ex;}}
 }
}
