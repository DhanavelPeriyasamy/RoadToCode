package com.codearena.judge;
import com.codearena.judge.compiler.Compiler;
import com.codearena.judge.executor.Executor;
import com.codearena.judge.evaluator.Evaluator;
import com.codearena.judge.sandbox.DockerSandbox;
import com.codearena.judge.worker.*;
public final class JudgeApplication {
 private JudgeApplication(){}
 private static String required(String name){String v=System.getenv(name);if(v==null||v.isBlank())throw new IllegalArgumentException("Missing "+name);return v;}
 public static void main(String[] args)throws Exception{
  boolean ci=Boolean.parseBoolean(System.getenv("RTC_TRUSTED_TESTS_ONLY"));
  // Plain runc is available exclusively through the test constructors, never this worker.
  if(ci)throw new IllegalArgumentException("Trusted-test runtime is not permitted in the database worker");
  var sandbox=new DockerSandbox("runsc",false);sandbox.verify();
  String url=required("JUDGE_DATABASE_URL");
  if(!url.startsWith("jdbc:postgresql:"))throw new IllegalArgumentException("Expected PostgreSQL JDBC URL");
  if(!url.matches(".*[?&]sslmode=verify-full(?:&.*)?$"))throw new IllegalArgumentException("Judge database requires sslmode=verify-full");
  var queue=new QueueRepository(url,required("JUDGE_DATABASE_USER"),required("JUDGE_DATABASE_PASSWORD"));
  System.out.println("RoadToCode judge ready; isolated runtime and images verified.");
  new JudgeWorker(queue,new Evaluator(new Compiler(sandbox),new Executor(sandbox))).run();
 }
}
