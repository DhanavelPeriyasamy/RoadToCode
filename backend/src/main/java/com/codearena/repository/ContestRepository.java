package com.codearena.repository;
import com.codearena.dto.Contracts.*;
import com.codearena.exception.ApiException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.time.Instant;
import java.util.*;
@Repository
public class ContestRepository {
 private final JdbcClient db;
 public ContestRepository(JdbcClient db){this.db=db;}
 public record Row(long id,String name,String description,Instant startsAt,int duration){}
 private Row row(ResultSet r,int n)throws SQLException{return new Row(r.getLong("id"),r.getString("name"),r.getString("description"),r.getTimestamp("starts_at").toInstant(),r.getInt("duration"));}
 private Contest view(Row r){var slugs=db.sql("SELECT p.slug FROM contest_problems cp JOIN problems p ON p.id=cp.problem_id WHERE cp.contest_id=? AND p.active ORDER BY p.id").param(r.id()).query(String.class).list();return new Contest(Long.toString(r.id()),r.name(),r.description(),r.startsAt(),r.duration(),slugs);}
 public List<Contest> list(){return db.sql("SELECT * FROM contests ORDER BY starts_at DESC LIMIT 100").query(this::row).list().stream().map(this::view).toList();}
 public Row lock(long id){return db.sql("SELECT * FROM contests WHERE id=? FOR UPDATE").param(id).query(this::row).optional().orElseThrow(()->ApiException.missing("Contest not found"));}
 public Contest one(long id){return view(db.sql("SELECT * FROM contests WHERE id=?").param(id).query(this::row).optional().orElseThrow(()->ApiException.missing("Contest not found")));}
 public long create(ContestInput r){return db.sql("INSERT INTO contests(name,description,starts_at,duration) VALUES(?,?,?,?) RETURNING id").params(r.name(),r.description(),Timestamp.from(r.startsAt()),r.duration()).query(Long.class).single();}
 public void addProblem(long id,ContestProblem p){db.sql("INSERT INTO contest_problems(contest_id,problem_id,points) SELECT ?,id,? FROM problems WHERE id=? AND active").params(id,p.points(),p.problemId()).update();}
 public boolean contains(long contest,long problem){return db.sql("SELECT EXISTS(SELECT 1 FROM contest_problems WHERE contest_id=? AND problem_id=?)").params(contest,problem).query(Boolean.class).single();}
 public boolean registered(long id,long user){return db.sql("SELECT EXISTS(SELECT 1 FROM contest_participants WHERE contest_id=? AND user_id=?)").params(id,user).query(Boolean.class).single();}
 public List<String> registrations(long user){return db.sql("SELECT contest_id::text FROM contest_participants WHERE user_id=? ORDER BY contest_id").param(user).query(String.class).list();}
 public void register(long id,long user){db.sql("INSERT INTO contest_participants(contest_id,user_id) VALUES(?,?) ON CONFLICT DO NOTHING").params(id,user).update();}
 public void withdraw(long id,long user){db.sql("DELETE FROM contest_participants WHERE contest_id=? AND user_id=?").params(id,user).update();}
 public List<Rank> ranks(long id){return db.sql("""
 WITH solved AS (SELECT s.user_id,s.problem_id,MIN(s.created_at) AS first_at FROM submissions s
 WHERE s.contest_id=? AND s.mode='SUBMIT' AND s.status='ACCEPTED' GROUP BY s.user_id,s.problem_id)
 SELECT u.username AS name,COUNT(s.problem_id) AS solved,COALESCE(SUM(cp.points),0) AS score,
 COALESCE(SUM(FLOOR(EXTRACT(EPOCH FROM (s.first_at-c.starts_at))/60)),0)::bigint AS penalty
 FROM contest_participants p JOIN users u ON u.id=p.user_id JOIN contests c ON c.id=p.contest_id
 LEFT JOIN solved s ON s.user_id=p.user_id LEFT JOIN contest_problems cp ON cp.contest_id=p.contest_id AND cp.problem_id=s.problem_id
 WHERE p.contest_id=? GROUP BY u.id,u.username ORDER BY score DESC,penalty ASC,u.username ASC LIMIT 100
 """).params(id,id).query(Rank.class).list();}
}
