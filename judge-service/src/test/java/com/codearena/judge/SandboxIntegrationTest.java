package com.codearena.judge;
import com.codearena.judge.compiler.Compiler;
import com.codearena.judge.executor.Executor;
import com.codearena.judge.evaluator.Evaluator;
import com.codearena.judge.model.Models.*;
import com.codearena.judge.sandbox.DockerSandbox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfEnvironmentVariable(named="RTC_SANDBOX_TEST",matches="true")
class SandboxIntegrationTest {
 private final DockerSandbox sandbox=new DockerSandbox(System.getenv().getOrDefault("RTC_TEST_RUNTIME","runsc"),true);
 private Evaluation evaluate(Language language,String code,String expected)throws Exception{
  sandbox.verify();return new Evaluator(new Compiler(sandbox),new Executor(sandbox)).evaluate(new Job(UUID.randomUUID(),1,1,language,code,"SUBMIT",null),List.of(new com.codearena.judge.model.Models.Test(1,"2",expected),new com.codearena.judge.model.Models.Test(2,"2",expected)));
 }
 @Test void allLanguages()throws Exception{
  Map<Language,String> sources=Map.of(Language.java,"import java.util.Scanner; public class Main {public static void main(String[] args){System.out.println(new Scanner(System.in).nextInt()*2);}}",Language.cpp,"#include <iostream>\nint main(){int x;std::cin>>x;std::cout<<x*2;}",Language.python,"print(int(input())*2)",Language.javascript,"console.log(Number(require('fs').readFileSync(0,'utf8'))*2)");
  for(var entry:sources.entrySet()){var r=evaluate(entry.getKey(),entry.getValue(),"4");assertEquals(Verdict.ACCEPTED,r.verdict(),entry.getKey().name());assertEquals(2,r.passed());assertNull(r.output());}
 }
 @Test void wrongAnswer()throws Exception{assertEquals(Verdict.WRONG_ANSWER,evaluate(Language.python,"print(3)","4").verdict());}
 @Test void compilationFailure()throws Exception{assertEquals(Verdict.COMPILATION_ERROR,evaluate(Language.java,"not java","4").verdict());}
 @Test void timeout()throws Exception{assertEquals(Verdict.TIME_LIMIT_EXCEEDED,evaluate(Language.python,"while True: pass","4").verdict());}
 @Test void outputLimit()throws Exception{assertEquals(Verdict.OUTPUT_LIMIT_EXCEEDED,evaluate(Language.python,"while True: print('x'*4096)","4").verdict());}
 @Test void runtimeFailure()throws Exception{assertEquals(Verdict.RUNTIME_ERROR,evaluate(Language.python,"raise ValueError('error')","4").verdict());}
 @Test void restrictedNetworkAndFiles()throws Exception{assertEquals(Verdict.ACCEPTED,evaluate(Language.python,"import socket,os,json\ntry:\n socket.create_connection(('1.1.1.1',443),0.2); net=True\nexcept OSError: net=False\nprint(json.dumps([net,os.path.exists('/var/run/docker.sock'),os.getuid()]))","[false,false,10001]").verdict());}
}
