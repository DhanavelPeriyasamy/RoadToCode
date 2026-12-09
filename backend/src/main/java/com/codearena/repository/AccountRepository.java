package com.codearena.repository;
import com.codearena.entity.Account;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public class AccountRepository {
 private final JdbcClient db;
 public AccountRepository(JdbcClient db){this.db=db;}
 private static final String FIELDS="id,username,email,password_hash,role,bio";
 public Optional<Account> byEmail(String email){return db.sql("SELECT "+FIELDS+" FROM users WHERE email=?").param(email).query(Account.class).optional();}
 public Optional<Account> byUsername(String username){return db.sql("SELECT "+FIELDS+" FROM users WHERE username=?").param(username).query(Account.class).optional();}
 public Optional<Account> byId(long id){return db.sql("SELECT "+FIELDS+" FROM users WHERE id=?").param(id).query(Account.class).optional();}
 public Account create(String username,String email,String hash,String role){return db.sql("INSERT INTO users(username,email,password_hash,role) VALUES (?,?,?,?) RETURNING "+FIELDS).params(username,email,hash,role).query(Account.class).single();}
 public void bio(long id,String bio){db.sql("UPDATE users SET bio=? WHERE id=?").params(bio,id).update();}
 public void saveRefresh(String hash,long id,java.time.Instant expires){db.sql("INSERT INTO refresh_tokens(token_hash,user_id,expires_at) VALUES(?,?,?)").params(hash,id,java.sql.Timestamp.from(expires)).update();}
 public Optional<Long> consumeRefresh(String hash){return db.sql("DELETE FROM refresh_tokens WHERE token_hash=? AND expires_at>now() RETURNING user_id").param(hash).query(Long.class).optional();}
 public void revoke(String hash){db.sql("DELETE FROM refresh_tokens WHERE token_hash=?").param(hash).update();}
}
