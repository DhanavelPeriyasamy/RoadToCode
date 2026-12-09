package com.codearena.repository;
import com.codearena.dto.Contracts.*;
import com.codearena.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;
@Repository
public class ProblemRepository {
 private final JdbcClient db; private final JdbcTemplate jdbc;
 public ProblemRepository(JdbcClient db,JdbcTemplate jdbc){this.db=db;this.jdbc=jdbc;}
 private record Row(long id,String slug,String title,String difficulty,List<String> tags,String description,List<String> constraints){}
 private Row row(ResultSet r,int n)throws SQLException{return new Row(r.getLong("id"),r.getString("slug"),r.getString("title"),r.getString("difficulty"),Arrays.asList((String[])r.getArray("tags").getArray()),r.getString("description"),Arrays.asList((String[])r.getArray("constraints").getArray()));}
 private Problem publicView(Row r){var examples=db.sql("SELECT input,expected_output AS output,explanation FROM test_cases WHERE problem_id=? AND NOT hidden ORDER BY id").param(r.id()).query(Example.class).list();return new Problem(r.id(),r.slug(),r.title(),r.difficulty(),r.tags(),r.description(),r.constraints(),examples);}
 public List<Problem> all(){return db.sql("SELECT * FROM problems WHERE active ORDER BY id LIMIT 500").query(this::row).list().stream().map(this::publicView).toList();}
 public Problem bySlug(String slug){return publicView(db.sql("SELECT * FROM problems WHERE active AND slug=?").param(slug).query(this::row).optional().orElseThrow(()->ApiException.missing("Problem not found")));}
 public Problem byId(long id){return publicView(db.sql("SELECT * FROM problems WHERE active AND id=?").param(id).query(this::row).optional().orElseThrow(()->ApiException.missing("Problem not found")));}
 public long create(ProblemInput p){return jdbc.query(con->{var s=con.prepareStatement("INSERT INTO problems(slug,title,description,difficulty,tags,constraints) VALUES(?,?,?,?,?,?) RETURNING id");s.setString(1,p.slug());s.setString(2,p.title());s.setString(3,p.description());s.setString(4,p.difficulty());s.setArray(5,con.createArrayOf("text",p.tags().toArray()));s.setArray(6,con.createArrayOf("text",p.constraints().toArray()));return s;},rs->{if(!rs.next())throw new IllegalStateException("Insert failed");return rs.getLong(1);});}
 public void update(long id,ProblemInput p){int n=jdbc.update(con->{var s=con.prepareStatement("UPDATE problems SET slug=?,title=?,description=?,difficulty=?,tags=?,constraints=? WHERE id=? AND active");s.setString(1,p.slug());s.setString(2,p.title());s.setString(3,p.description());s.setString(4,p.difficulty());s.setArray(5,con.createArrayOf("text",p.tags().toArray()));s.setArray(6,con.createArrayOf("text",p.constraints().toArray()));s.setLong(7,id);return s;});if(n==0)throw ApiException.missing("Problem not found");}
 public List<AdminTestCase> cases(long id){return db.sql("SELECT id,input,expected_output AS output,explanation,hidden FROM test_cases WHERE problem_id=? ORDER BY id").param(id).query(AdminTestCase.class).list();}
 public void addCase(long id,TestInput t){db.sql("INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) VALUES(?,?,?,?,?)").params(id,t.input(),t.output(),t.explanation()==null?"":t.explanation(),t.hidden()).update();}
 public void archive(long id){if(db.sql("UPDATE problems SET active=false WHERE id=? AND active").param(id).update()==0)throw ApiException.missing("Problem not found");}
 public List<String> bookmarks(long user){return db.sql("SELECT p.slug FROM bookmarks b JOIN problems p ON p.id=b.problem_id WHERE b.user_id=? AND p.active ORDER BY p.id").param(user).query(String.class).list();}
 public void bookmark(long user,long problem){db.sql("INSERT INTO bookmarks(user_id,problem_id) VALUES(?,?) ON CONFLICT DO NOTHING").params(user,problem).update();}
 public void unbookmark(long user,long problem){db.sql("DELETE FROM bookmarks WHERE user_id=? AND problem_id=?").params(user,problem).update();}
}
