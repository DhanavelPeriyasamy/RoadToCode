package com.codearena.judge;
import com.fasterxml.jackson.databind.*;
import com.sun.net.httpserver.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.codearena.judge.HostedModels.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named="RTC_HOSTED_TEST",matches="true")
class HostedJudgeIntegrationTest {
 @Autowired JdbcClient db; @Autowired PlatformTransactionManager manager;
 @Test void persistsHostedVerdictsWithPrivateExpectedOutputs()throws Exception{
  HostedQueue queue=new HostedQueue(db,new TransactionTemplate(manager));
  String name="h_"+UUID.randomUUID().toString().substring(0,8);
  long user=db.sql("INSERT INTO users(username,email,password_hash) VALUES(?,?,?) RETURNING id").params(name,name+"@example.test","fixture").query(Long.class).single();
  long problem=db.sql("INSERT INTO problems(slug,title,description,difficulty) VALUES(?,?,?,'Easy') RETURNING id").params(name,"Double","Read and double a JSON integer").query(Long.class).single();
  db.sql("INSERT INTO test_cases(problem_id,input,expected_output,hidden) VALUES(?,?,?,false),(?,?,?,true)").params(problem,"2","4",problem,"12345678901234567890","24691357802469135780").update();
  UUID id=UUID.randomUUID();
  db.sql("INSERT INTO submissions(id,user_id,problem_id,language,code,mode) VALUES(?,?,?,'python','double input','SUBMIT')").params(id,user,problem).update();
  db.sql("INSERT INTO judge_jobs(submission_id,created_at) VALUES(?,'2000-01-01T00:00:00Z')").param(id).update();
  var job=queue.claim().orElseThrow();assertEquals(id,job.id());assertTrue(queue.renew(job));
  var mapper=new ObjectMapper();var requests=new ArrayList<JsonNode>();var tokens=new HashMap<String,String>();
  var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  server.createContext("/submissions",x->{
   Object body;int status;
   if(x.getRequestMethod().equals("POST")){
    JsonNode request=mapper.readTree(x.getRequestBody());requests.add(request);
    String input=new String(Base64.getDecoder().decode(request.path("stdin").asText()),StandardCharsets.UTF_8);
    String token=UUID.randomUUID().toString();tokens.put(token,new java.math.BigInteger(input).multiply(java.math.BigInteger.TWO).toString());
    body=Map.of("token",token);status=201;
   }else{
    String token=x.getRequestURI().getPath().substring("/submissions/".length());
    body=Map.of("status",Map.of("id",3),"stdout",Base64.getEncoder().encodeToString(tokens.get(token).getBytes(StandardCharsets.UTF_8)),"time","0.001","memory",128);status=200;
   }
   byte[] bytes=mapper.writeValueAsBytes(body);x.sendResponseHeaders(status,bytes.length);try(var out=x.getResponseBody()){out.write(bytes);}
  });server.start();
  try{
   var client=new Judge0Client("fixture-key",Map.of("python",71),URI.create("http://127.0.0.1:"+server.getAddress().getPort()),HttpClient.newHttpClient());
   var tests=queue.tests(job);assertEquals(2,tests.size());assertTrue(queue.reserve(2,2));assertFalse(queue.reserve(1,2));
   var result=new HostedEvaluator(client,queue).evaluate(job,tests);assertEquals(Verdict.ACCEPTED,result.verdict());assertEquals(2,result.passed());assertNull(result.output());
   assertTrue(queue.finish(job,result));assertFalse(queue.finish(job,result));assertEquals(2,requests.size());
   for(JsonNode req:requests){assertFalse(req.has("expected_output"));assertFalse(req.toString().contains("24691357802469135780"));}
   assertEquals("ACCEPTED",db.sql("SELECT status FROM submissions WHERE id=?").param(id).query(String.class).single());
   assertEquals(2L,db.sql("SELECT count(*) FROM submission_results WHERE submission_id=?").param(id).query(Long.class).single());
   assertEquals(128L,db.sql("SELECT memory_kb FROM submissions WHERE id=?").param(id).query(Long.class).single());
   assertEquals(0L,db.sql("SELECT count(*) FROM submissions WHERE id=? AND output IS NOT NULL").param(id).query(Long.class).single());
  }finally{server.stop(0);}
 }
}
