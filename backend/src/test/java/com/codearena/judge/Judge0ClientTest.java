package com.codearena.judge;
import com.fasterxml.jackson.databind.*;
import com.sun.net.httpserver.*;
import org.junit.jupiter.api.*;
import java.net.*;
import java.net.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static com.codearena.judge.HostedModels.Verdict;

class Judge0ClientTest {
 private static final ObjectMapper JSON=new ObjectMapper();
 private HttpServer server;
 private Judge0Client client;
 private final AtomicReference<JsonNode> submitted=new AtomicReference<>();
 private final AtomicReference<String> keySeen=new AtomicReference<>();
 private final AtomicReference<Integer> status=new AtomicReference<>(3);
 private final AtomicReference<String> output=new AtomicReference<>("42");
 private String encode(String s){return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
 @BeforeEach void start()throws Exception{
  server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  server.createContext("/languages",x->reply(x,200,List.of(Map.of("id",71,"name","Python (3.8.1)"))));
  server.createContext("/submissions",x->{
   if(x.getRequestMethod().equals("POST")){
    keySeen.set(x.getRequestHeaders().getFirst("X-RapidAPI-Key"));
    submitted.set(JSON.readTree(x.getRequestBody()));
    reply(x,201,Map.of("token","test-token"));
   }else reply(x,200,Map.of("status",Map.of("id",status.get()),"stdout",encode(output.get()),"stderr","","compile_output","","time","0.012","memory",256));
  });
  server.start();
  client=new Judge0Client("test-only-secret",Map.of("python",71),URI.create("http://127.0.0.1:"+server.getAddress().getPort()),HttpClient.newHttpClient());
 }
 @AfterEach void stop(){server.stop(0);}
 private void reply(HttpExchange x,int code,Object body)throws IOException{
  byte[] b=JSON.writeValueAsBytes(body);x.getResponseHeaders().set("Content-Type","application/json");x.sendResponseHeaders(code,b.length);try(var out=x.getResponseBody()){out.write(b);}
 }
 @Test void submitsOnlySourceAndInputAndReadsResult()throws Exception{
  client.verifyLanguages();var r=client.execute("python","print(42)","private-input");
  assertEquals(Verdict.COMPLETED,r.verdict());assertEquals("42",r.stdout());assertEquals(12L,r.runtimeMs());assertEquals(256L,r.memoryKb());
  assertEquals("test-only-secret",keySeen.get());JsonNode payload=submitted.get();
  assertEquals(71,payload.path("language_id").asInt());assertEquals(encode("print(42)"),payload.path("source_code").asText());assertEquals(encode("private-input"),payload.path("stdin").asText());
  assertFalse(payload.has("expected_output"));assertFalse(payload.has("callback_url"));assertFalse(payload.path("enable_network").asBoolean(true));
 }
 @Test void mapsCompileAndTimeFailures()throws Exception{
  status.set(6);assertEquals(Verdict.COMPILATION_ERROR,client.execute("python","invalid","").verdict());
  status.set(5);assertEquals(Verdict.TIME_LIMIT_EXCEEDED,client.execute("python","loop","").verdict());
 }
 @Test void rejectsProviderInternalFailure()throws Exception{
  status.set(13);assertThrows(IOException.class,()->client.execute("python","x",""));
 }
 @Test void boundsOutput()throws Exception{
  output.set("x".repeat(65537));assertEquals(Verdict.OUTPUT_LIMIT_EXCEEDED,client.execute("python","x","").verdict());
 }
 @Test void exactJsonComparison(){
  assertTrue(JsonOutput.matches("24691357802469135780","24691357802469135780"));
  assertFalse(JsonOutput.matches("24691357802469135780","24691357802469135781"));
  assertTrue(JsonOutput.matches("[1, true]","[1,true]"));assertFalse(JsonOutput.matches("true","true false"));
 }
}
