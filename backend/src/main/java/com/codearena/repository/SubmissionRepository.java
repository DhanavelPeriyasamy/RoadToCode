package com.codearena.repository;
import com.codearena.dto.Contracts.*;
import com.codearena.exception.ApiException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;
@Repository
public class SubmissionRepository {
 private final JdbcClient db;
 public SubmissionRepository(JdbcClient db){this.db=db;}
 private static final String SELECT="SELECT s.*,p.title AS problem,p.slug FROM submissions s JOIN problems p ON p.id=s.problem_id ";
 private Submission row(ResultSet r,int n)throws SQLException{return new Submission(r.getObject("id",UUID.class),r.getString("problem"),r.getString("slug"),r.getString("language"),r.getString("status"),r.getTimestamp("created_at").toInstant(),r.getString("code"),r.getString("mode"),r.getObject("runtime_ms",Long.class),r.getObject("memory_kb",Long.class),r.getObject("passed_count",Integer.class),r.getObject("total_count",Integer.class),r.getString("mode").equals("RUN")?r.getString("output"):null);}
 public List<Submission> mine(long user){return db.sql(SELECT+"WHERE s.user_id=? ORDER BY s.created_at DESC LIMIT 100").param(user).query(this::row).list();}
 public Submission owned(long user,UUID id){return db.sql(SELECT+"WHERE s.user_id=? AND s.id=?").params(user,id).query(this::row).optional().orElseThrow(()->ApiException.missing("Submission not found"));}
 public void lockUser(long user){db.sql("SELECT id FROM users WHERE id=? FOR UPDATE").param(user).query(Long.class).single();}
 public long active(long user){return db.sql("SELECT count(*) FROM submissions WHERE user_id=? AND status IN ('QUEUED','PROCESSING')").param(user).query(Long.class).single();}
 public long totalActive(){return db.sql("SELECT count(*) FROM judge_jobs WHERE state IN ('QUEUED','PROCESSING')").query(Long.class).single();}
 public void lockQueue(){db.sql("SELECT id FROM queue_control WHERE id=1 FOR UPDATE").query(Integer.class).single();}
 public void create(UUID id,long user,long problem,Long contest,SubmissionInput r,String mode,String inputFormat){
  db.sql("INSERT INTO submissions(id,user_id,problem_id,contest_id,language,code,mode,custom_input,input_format) VALUES(:id,:uid,:pid,:cid,:lang,:code,:mode,:input,:format)")
   .param("id",id).param("uid",user).param("pid",problem).param("cid",contest,Types.BIGINT).param("lang",r.language()).param("code",r.sourceCode()).param("mode",mode).param("format",inputFormat).param("input",mode.equals("RUN")?r.input():null,Types.VARCHAR).update();
  db.sql("INSERT INTO judge_jobs(submission_id) VALUES(?)").param(id).update();
 }
 public JudgeStatus judgeStatus(){return db.sql("""
 SELECT COALESCE((SELECT last_seen>now()-interval '90 seconds' FROM judge_heartbeat WHERE id=1),false) AS worker_recently_seen,
 count(*) FILTER(WHERE state='QUEUED') AS queued,count(*) FILTER(WHERE state='PROCESSING') AS processing FROM judge_jobs
 """).query(JudgeStatus.class).single();}
 public List<String> solved(long user){return db.sql("SELECT DISTINCT p.slug FROM submissions s JOIN problems p ON p.id=s.problem_id WHERE s.user_id=? AND s.mode='SUBMIT' AND s.status='ACCEPTED' AND s.passed_count=s.total_count AND s.total_count>0 ORDER BY p.slug").param(user).query(String.class).list();}
 public Analytics analytics(long user){return db.sql("""
 SELECT COUNT(*) AS submissions,COUNT(DISTINCT problem_id) AS attempted,
 COUNT(DISTINCT problem_id) FILTER (WHERE status='ACCEPTED') AS solved,
 COUNT(*) FILTER (WHERE status='ACCEPTED') AS accepted,
 COUNT(*) FILTER (WHERE status NOT IN ('QUEUED','PROCESSING','INTERNAL_ERROR')) AS evaluated
 FROM submissions WHERE user_id=? AND mode='SUBMIT'
 """).param(user).query(Analytics.class).single();}
 public List<Rank> rankings(){return db.sql("""
 WITH solved AS (SELECT DISTINCT user_id,problem_id FROM submissions WHERE mode='SUBMIT' AND status='ACCEPTED')
 SELECT u.username AS name,count(*) AS solved,SUM(CASE p.difficulty WHEN 'Easy' THEN 100 WHEN 'Medium' THEN 200 ELSE 300 END)::bigint AS score,0::bigint AS penalty
 FROM solved s JOIN users u ON u.id=s.user_id JOIN problems p ON p.id=s.problem_id GROUP BY u.id,u.username ORDER BY score DESC,solved DESC,name ASC LIMIT 100
 """).query(Rank.class).list();}
}
