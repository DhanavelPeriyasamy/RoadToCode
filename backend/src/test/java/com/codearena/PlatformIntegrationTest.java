package com.codearena;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import java.util.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest @AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named="DATABASE_PASSWORD",matches=".+")
class PlatformIntegrationTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired JdbcClient db;
 private record Session(String token,String refresh,String name){}
 private Session register() throws Exception {
  String name="u_"+UUID.randomUUID().toString().replace("-","").substring(0,16);
  var result=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("username",name,"email",name+"@example.org","password","Integration-password-2026!"))))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.profile.role").value("USER")).andReturn();
  var body=json.readTree(result.getResponse().getContentAsString());return new Session(body.get("accessToken").asText(),body.get("refreshToken").asText(),name);
 }
 private String bearer(Session s){return "Bearer "+s.token();}
 @Test void registrationRefreshAndPrivateEndpoints() throws Exception {
  var s=register();
  mvc.perform(get("/api/auth/me").header("Authorization",bearer(s))).andExpect(status().isOk()).andExpect(jsonPath("$.username").value(s.name()));
  mvc.perform(get("/api/submissions/me")).andExpect(status().isUnauthorized());
  String refresh=json.writeValueAsString(Map.of("refreshToken",s.refresh()));
  mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(refresh)).andExpect(status().isOk());
  mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(refresh)).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/admin/problems").header("Authorization",bearer(s)).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
 }
 @Test void publicLibraryDoesNotRevealHiddenCases() throws Exception {
  long id=db.sql("SELECT id FROM problems WHERE slug='pair-sum'").query(Long.class).single();
  db.sql("INSERT INTO test_cases(problem_id,input,expected_output,hidden) VALUES(?,?,?,true)").params(id,"PRIVATE_CASE_SENTINEL","PRIVATE_OUTPUT_SENTINEL").update();
  var body=mvc.perform(get("/api/problems/pair-sum")).andExpect(status().isOk()).andExpect(jsonPath("$.examples").isArray()).andReturn().getResponse().getContentAsString();
  assertFalse(body.contains("PRIVATE_CASE_SENTINEL"));assertFalse(body.contains("PRIVATE_OUTPUT_SENTINEL"));
 }
 @Test void submissionIsDurableAndOwnerScoped() throws Exception {
  var a=register();var b=register();long pid=db.sql("SELECT id FROM problems WHERE slug='mirror-word'").query(Long.class).single();
  var request=json.writeValueAsString(Map.of("problemId",pid,"language","java","sourceCode","public class Main { public static void main(String[] args) {} }"));
  var result=mvc.perform(post("/api/submissions").header("Authorization",bearer(a)).contentType(MediaType.APPLICATION_JSON).content(request))
   .andExpect(status().isAccepted()).andExpect(jsonPath("$.status").value("QUEUED")).andReturn();
  String id=json.readTree(result.getResponse().getContentAsString()).get("id").asText();
  assertEquals("QUEUED",db.sql("SELECT state FROM judge_jobs WHERE submission_id=?").param(UUID.fromString(id)).query(String.class).single());
  mvc.perform(get("/api/submissions/"+id).header("Authorization",bearer(a))).andExpect(status().isOk());
  mvc.perform(get("/api/submissions/"+id).header("Authorization",bearer(b))).andExpect(status().isNotFound());
  mvc.perform(get("/api/analytics/me").header("Authorization",bearer(a))).andExpect(status().isOk()).andExpect(jsonPath("$.submissions").value(1)).andExpect(jsonPath("$.evaluated").value(0));
 }
 @Test void bookmarksAndDiscussionsPersist() throws Exception {
  var s=register();
  mvc.perform(put("/api/bookmarks/pair-sum").header("Authorization",bearer(s))).andExpect(status().isNoContent());
  mvc.perform(get("/api/bookmarks").header("Authorization",bearer(s))).andExpect(status().isOk()).andExpect(jsonPath("$[0]").value("pair-sum"));
  mvc.perform(delete("/api/bookmarks/pair-sum").header("Authorization",bearer(s))).andExpect(status().isNoContent());
  mvc.perform(post("/api/discussions").header("Authorization",bearer(s)).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Algorithm strategy\",\"body\":\"Explain your complexity.\"}")).andExpect(status().isCreated());
 }

 @Test void administratorCanPublishEditAndInspectPrivateCases() throws Exception {
  var account=register();
  db.sql("UPDATE users SET role='ADMIN' WHERE username=?").param(account.name()).update();
  var signedIn=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("email",account.name()+"@example.org","password","Integration-password-2026!")))).andExpect(status().isOk()).andExpect(jsonPath("$.profile.role").value("ADMIN")).andReturn();
  String admin="Bearer "+json.readTree(signedIn.getResponse().getContentAsString()).get("accessToken").asText();
  String slug="admin-check-"+UUID.randomUUID().toString().substring(0,8);
  Map<String,Object> problem=new HashMap<>();
  problem.put("slug",slug);problem.put("title","Addition check");problem.put("description","Read two integers and print their sum.");problem.put("difficulty","Easy");problem.put("tags",List.of("Mathematics"));problem.put("constraints",List.of("Two integers"));
  problem.put("examples",List.of(Map.of("input","1 2","output","3","hidden",false),Map.of("input","101 103","output","204","hidden",true)));
  var created=mvc.perform(post("/api/admin/problems").header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(problem))).andExpect(status().isCreated()).andExpect(jsonPath("$.examples.length()").value(1)).andReturn();
  long id=json.readTree(created.getResponse().getContentAsString()).get("id").asLong();
  mvc.perform(get("/api/admin/problems/"+id+"/test-cases").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[1].hidden").value(true));
  mvc.perform(get("/api/admin/problems/"+id+"/test-cases").header("Authorization",bearer(register()))).andExpect(status().isForbidden());
  mvc.perform(get("/api/problems/"+slug)).andExpect(status().isOk()).andExpect(jsonPath("$.examples.length()").value(1));
  problem.put("title","Updated addition check");problem.put("examples",List.of());
  mvc.perform(put("/api/admin/problems/"+id).header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(problem))).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Updated addition check"));
  mvc.perform(get("/api/admin/problems/"+id+"/test-cases").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
  mvc.perform(get("/")).andExpect(status().isOk()).andExpect(jsonPath("$.service").value("RoadToCode API"));
 }
}
