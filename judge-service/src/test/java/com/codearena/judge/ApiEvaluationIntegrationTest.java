package com.codearena.judge;
import com.codearena.judge.compiler.Compiler;
import com.codearena.judge.executor.Executor;
import com.codearena.judge.evaluator.Evaluator;
import com.codearena.judge.sandbox.DockerSandbox;
import com.codearena.judge.worker.*;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.net.URI;
import java.net.http.*;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named="RTC_API_TEST",matches="true")
class ApiEvaluationIntegrationTest {
 private final ObjectMapper json=new ObjectMapper();
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 private final String api=System.getenv("RTC_API_URL");
 private final String url=System.getenv("RTC_TEST_DB_URL");
 private final String owner=System.getenv("RTC_TEST_DB_USER"),ownerPassword=System.getenv("RTC_TEST_DB_PASSWORD");
 private final String judge=System.getenv("RTC_JUDGE_TEST_USER"),judgePassword=System.getenv("RTC_JUDGE_TEST_PASSWORD");
 private JsonNode request(String path,String method,String token,Object body,int status)throws Exception{
  var builder=HttpRequest.newBuilder(URI.create(api+path)).timeout(Duration.ofSeconds(20)).header("Accept","application/json");
  if(token!=null)builder.header("Authorization","Bearer "+token);
  if(body!=null)builder.header("Content-Type","application/json");
  var response=http.send(builder.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build(),HttpResponse.BodyHandlers.ofString());
  assertEquals(status,response.statusCode(),path);return response.body().isBlank()?json.nullNode():json.readTree(response.body());
 }
 private String register(String name)throws Exception{
  return request("/auth/register","POST",null,Map.of("username",name,"email",name+"@example.test","password","Fixture-only-password-2026!"),201).get("accessToken").asText();
 }
 @Test void apiToRestrictedWorkerToPersistedVerdicts()throws Exception{
  String adminName="api_admin_"+UUID.randomUUID().toString().substring(0,8);
  register(adminName);
  try(Connection c=DriverManager.getConnection(url,owner,ownerPassword);PreparedStatement p=c.prepareStatement("UPDATE users SET role='ADMIN' WHERE username=?")){p.setString(1,adminName);assertEquals(1,p.executeUpdate());}
  String admin=request("/auth/login","POST",null,Map.of("email",adminName+"@example.test","password","Fixture-only-password-2026!"),200).get("accessToken").asText();
  String user=register("api_user_"+UUID.randomUUID().toString().substring(0,8));
  String slug="api-integration-"+UUID.randomUUID().toString().substring(0,8);
  var created=request("/admin/problems","POST",admin,Map.of("slug",slug,"title","Double an integer","description","Read one JSON integer and output twice its value.","difficulty","Easy","tags",List.of("Math"),"constraints",List.of("Integer input"),"examples",List.of(Map.of("input","2","output","4","hidden",false),Map.of("input","12345678901234567890","output","24691357802469135780","hidden",true))),201);
  long problemId=created.get("id").asLong();assertEquals(1,created.get("examples").size());
  assertEquals(1,request("/problems/"+slug,"GET",null,null,200).get("examples").size());
  request("/admin/problems/"+problemId+"/test-cases","GET",user,null,403);
  var sandbox=new DockerSandbox(System.getenv().getOrDefault("RTC_TEST_RUNTIME","runsc"),true);sandbox.verify();
  var repo=new QueueRepository(url,judge,judgePassword);
  var worker=new JudgeWorker(repo,new Evaluator(new Compiler(sandbox),new Executor(sandbox)));
  var submitted=request("/submissions","POST",user,Map.of("problemId",problemId,"language","python","sourceCode","import json,sys; print(json.dumps(2*json.load(sys.stdin)))"),202);
  assertEquals("QUEUED",submitted.get("status").asText());assertTrue(worker.once());
  String id=submitted.get("id").asText();
  var evaluated=request("/submissions/"+id,"GET",user,null,200);
  assertEquals("ACCEPTED",evaluated.get("status").asText());assertEquals(2,evaluated.get("passedCount").asInt());assertEquals(2,evaluated.get("totalCount").asInt());assertTrue(evaluated.get("output").isNull());
  var wrong=request("/submissions","POST",user,Map.of("problemId",problemId,"language","python","sourceCode","print(0)"),202);assertTrue(worker.once());
  assertEquals("WRONG_ANSWER",request("/submissions/"+wrong.get("id").asText(),"GET",user,null,200).get("status").asText());
  var run=request("/code/run","POST",user,Map.of("problemId",problemId,"language","python","sourceCode","print(int(input())+1)","input","9"),202);assertTrue(worker.once());
  var completed=request("/submissions/"+run.get("id").asText(),"GET",user,null,200);assertEquals("COMPLETED",completed.get("status").asText());assertEquals("10",completed.get("output").asText().strip());
  var status=request("/judge/status","GET",null,null,200);assertTrue(status.get("workerRecentlySeen").asBoolean());assertEquals(0,status.get("queued").asInt());
  assertEquals(1,request("/analytics/me","GET",user,null,200).get("solved").asInt());
  String typedSlug="typed-parity-"+UUID.randomUUID().toString().substring(0,8);
  var typed=request("/admin/problems","POST",admin,Map.of("slug",typedSlug,"title","Sum parity","description","Input: [a,b].\nOutput: String.\nRead one JSON value from standard input. Print one compact JSON value to standard output (no prompts or extra text).","difficulty","Easy","tags",List.of("Math"),"constraints",List.of("Two integers"),"examples",List.of(Map.of("input","[2,3]","output","\"odd\"","hidden",false),Map.of("input","[7,5]","output","\"even\"","hidden",true))),201);
  long typedId=typed.get("id").asLong();
  assertEquals(1,typed.get("examples").size());assertEquals("2\n3\n",typed.get("examples").get(0).get("practiceInput").asText());assertEquals("odd",typed.get("examples").get(0).get("practiceOutput").asText());
  assertFalse(request("/problems/"+typedSlug,"GET",null,null,200).toString().contains("[7,5]"));
  var partial=request("/submissions","POST",user,Map.of("problemId",typedId,"language","javascript","inputFormat","TYPED","sourceCode","console.log('odd')"),202);
  assertTrue(worker.once());
  var failed=request("/submissions/"+partial.get("id").asText(),"GET",user,null,200);
  assertEquals("WRONG_ANSWER",failed.get("status").asText());assertEquals(1,failed.get("passedCount").asInt());assertFalse(request("/solved","GET",user,null,200).toString().contains(typedSlug));
  var typedSubmission=request("/submissions","POST",user,Map.of("problemId",typedId,"language","javascript","inputFormat","TYPED","sourceCode","const a=BigInt(readline());const b=BigInt(readline());console.log((a+b)%2n===0n?'even':'odd');"),202);
  assertTrue(worker.once());var typedResult=request("/submissions/"+typedSubmission.get("id").asText(),"GET",user,null,200);
  assertEquals("ACCEPTED",typedResult.get("status").asText());assertEquals(2,typedResult.get("passedCount").asInt());
  assertTrue(request("/solved","GET",user,null,200).toString().contains(typedSlug));
  assertEquals(2,request("/analytics/me","GET",user,null,200).get("solved").asInt());
  try(Connection c=DriverManager.getConnection(url,judge,judgePassword);Statement stmt=c.createStatement()){
   assertThrows(SQLException.class,()->stmt.executeQuery("SELECT password_hash FROM users"));
   assertThrows(SQLException.class,()->stmt.executeUpdate("UPDATE test_cases SET expected_output='0' WHERE problem_id="+problemId));
  }
 }
}
