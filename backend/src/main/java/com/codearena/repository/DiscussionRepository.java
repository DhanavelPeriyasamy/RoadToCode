package com.codearena.repository;
import com.codearena.dto.Contracts.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public class DiscussionRepository {
 private final JdbcClient db;
 public DiscussionRepository(JdbcClient db){this.db=db;}
 public List<Discussion> all(){return db.sql("SELECT d.id,u.username AS author,d.title,d.body,d.created_at FROM discussions d JOIN users u ON u.id=d.user_id ORDER BY d.created_at DESC LIMIT 100").query((r,n)->new Discussion(r.getObject("id",UUID.class),r.getString("author"),r.getString("title"),r.getString("body"),r.getTimestamp("created_at").toInstant())).list();}
 public void create(long user,DiscussionInput input){db.sql("INSERT INTO discussions(id,user_id,title,body) VALUES(?,?,?,?)").params(UUID.randomUUID(),user,input.title().strip(),input.body().strip()).update();}
}
