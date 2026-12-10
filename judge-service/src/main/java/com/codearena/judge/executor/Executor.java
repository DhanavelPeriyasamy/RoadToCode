package com.codearena.judge.executor;
import com.codearena.judge.sandbox.DockerSandbox;
import com.codearena.judge.model.Models.*;
import java.nio.charset.StandardCharsets;
public final class Executor {
 private final DockerSandbox sandbox;
 public Executor(DockerSandbox sandbox){this.sandbox=sandbox;}
 public Execution run(Language language,String artifact,String input)throws Exception{
  return sandbox.execute(language,"run",(artifact+"\n"+input+(input.endsWith("\n")?"":"\n")).getBytes(StandardCharsets.UTF_8),8,65536);
 }
}
