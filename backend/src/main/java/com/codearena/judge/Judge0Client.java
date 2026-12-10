package com.codearena.judge;
import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.math.BigDecimal;
import java.io.*;
import java.util.*;
import static com.codearena.judge.HostedModels.*;

final class Judge0Client {
 static final String HOST="judge0-ce.p.rapidapi.com";
 private static final int BODY_LIMIT=512*1024,OUTPUT_LIMIT=65536;
 private final HttpClient http;
 private final ObjectMapper json;
 private final String key;
 private final URI base;
 private final Map<String,Integer> ids;
 Judge0Client(String key,Map<String,Integer> ids){
  this(key,ids,URI.create("https://"+HOST),HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NEVER).build());
 }
 // Package-private test seam; production always uses the fixed HTTPS origin.
 Judge0Client(String key,Map<String,Integer> ids,URI base,HttpClient http){
  if(key==null||key.isBlank()||key.chars().anyMatch(c->c<=32||c>=127))throw new IllegalArgumentException("Configure a valid JUDGE0_API_KEY");
  this.key=key;this.ids=Map.copyOf(ids);this.base=base;this.http=http;this.json=new ObjectMapper();
 }
 void verifyLanguages() throws Exception {
  JsonNode rows=send("/languages","GET",null);
  if(!rows.isArray())throw new IOException("Invalid Judge0 language response");
  for(var entry:ids.entrySet()){
   boolean found=false;
   for(JsonNode row:rows)if(row.path("id").asInt()==entry.getValue()){
    String name=row.path("name").asText().toLowerCase(Locale.ROOT);
    found=switch(entry.getKey()){case "java"->name.startsWith("java (")||name.startsWith("java ");case "python"->name.startsWith("python (")||name.startsWith("python ");case "cpp"->name.startsWith("c++");case "javascript"->name.startsWith("javascript");default->false;};
   }
   if(!found)throw new IOException("Configured Judge0 language ID unavailable: "+entry.getKey());
  }
 }
 Result execute(String language,String source,String input)throws Exception{
  Integer id=ids.get(language);if(id==null)throw new IOException("Unsupported language");
  // Only code, stdin and fixed limits leave RoadToCode; never expected_output.
  Map<String,Object> body=new LinkedHashMap<>();
  body.put("language_id",id);body.put("source_code",encode(source));body.put("stdin",encode(input));
  body.put("cpu_time_limit",3);body.put("wall_time_limit",8);body.put("memory_limit",262144);
  body.put("max_processes_and_or_threads",64);body.put("max_file_size",1024);body.put("enable_network",false);
  body.put("number_of_runs",1);
  long deadline=System.nanoTime()+Duration.ofSeconds(45).toNanos();
  JsonNode created=send("/submissions?base64_encoded=true&wait=false","POST",body);
  String token=created.path("token").asText();
  if(!token.matches("[a-zA-Z0-9_-]{1,100}"))throw new IOException("Invalid execution token");
  int delay=1000;
  while(System.nanoTime()<deadline){
   Thread.sleep(delay);delay=Math.min(3000,delay+500);
   JsonNode result=send("/submissions/"+token+"?base64_encoded=true&fields=status,stdout,stderr,compile_output,time,memory","GET",null);
   int status=result.path("status").path("id").asInt(-1);
   if(status==1||status==2)continue;
   if(status==13||status==14||status<3||status>14)throw new IOException("Judge0 infrastructure or unsupported status");
   Verdict verdict=switch(status){case 3->Verdict.COMPLETED;case 4->Verdict.WRONG_ANSWER;case 5->Verdict.TIME_LIMIT_EXCEEDED;case 6->Verdict.COMPILATION_ERROR;default->Verdict.RUNTIME_ERROR;};
   try{
    String stdout=decode(result.get("stdout"));String stderr=decode(result.get("stderr"));String compiler=decode(result.get("compile_output"));
    return new Result(verdict,stdout,compiler.isBlank()?stderr:compiler,millis(result.get("time")),memory(result.get("memory")));
   }catch(OutputLimit e){return new Result(Verdict.OUTPUT_LIMIT_EXCEEDED,"","Output exceeded RoadToCode limit",null,null);}
  }
  throw new IOException("Judge0 result polling deadline exceeded");
 }
 private JsonNode send(String path,String method,Object payload)throws Exception{
  var builder=HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofSeconds(12)).header("Accept","application/json").header("X-RapidAPI-Key",key).header("X-RapidAPI-Host",HOST);
  if(payload!=null)builder.header("Content-Type","application/json");
  var response=http.send(builder.method(method,payload==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(json.writeValueAsString(payload))).build(),HttpResponse.BodyHandlers.ofInputStream());
  try(var stream=response.body()){
   if(response.statusCode()<200||response.statusCode()>=300)throw new IOException("Judge0 HTTP "+response.statusCode());
   byte[] bytes=stream.readNBytes(BODY_LIMIT+1);if(bytes.length>BODY_LIMIT)throw new IOException("Judge0 response exceeds bound");
   return json.readTree(bytes);
  }
 }
 private static String encode(String s){return Base64.getEncoder().encodeToString((s==null?"":s).getBytes(StandardCharsets.UTF_8));}
 private static String decode(JsonNode n)throws IOException{
  if(n==null||n.isNull())return "";
  try{byte[] raw=Base64.getMimeDecoder().decode(n.asText());if(raw.length>OUTPUT_LIMIT)throw new OutputLimit();return new String(raw,StandardCharsets.UTF_8);}catch(IllegalArgumentException e){throw new IOException("Invalid encoded Judge0 result");}
 }
 private static Long millis(JsonNode n){try{if(n==null||n.isNull())return null;return Math.max(0,new BigDecimal(n.asText()).movePointRight(3).longValueExact());}catch(Exception e){return null;}}
 private static Long memory(JsonNode n){return n==null||n.isNull()||!n.canConvertToLong()||n.asLong()<0?null:n.asLong();}
 private static final class OutputLimit extends IOException{}
}
