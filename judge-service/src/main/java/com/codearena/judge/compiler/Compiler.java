package com.codearena.judge.compiler;
import com.codearena.judge.model.Models.*;
import com.codearena.judge.sandbox.DockerSandbox;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.io.IOException;
public final class Compiler {
 private final DockerSandbox sandbox;
 public Compiler(DockerSandbox sandbox){this.sandbox=sandbox;}
 public Execution compile(Language language,String source)throws Exception{
  if(source.getBytes(StandardCharsets.UTF_8).length>65536)throw new IOException("Source exceeds limit");
  byte[] encoded=(Base64.getEncoder().encodeToString(source.getBytes(StandardCharsets.UTF_8))+"\n").getBytes(StandardCharsets.US_ASCII);
  Execution result=sandbox.execute(language,"compile",encoded,30,2*1024*1024);
  if(result.verdict()==Verdict.COMPLETED){
   String artifact=result.stdout().strip();
   try{if(artifact.isEmpty()||Base64.getDecoder().decode(artifact).length==0)throw new IllegalArgumentException();}
   catch(IllegalArgumentException e){throw new IOException("Invalid compiler artifact");}
   return new Execution(result.verdict(),artifact,"",result.runtimeMs());
  }
  return result;
 }
}
