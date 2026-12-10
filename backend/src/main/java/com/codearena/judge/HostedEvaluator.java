package com.codearena.judge;
import java.util.*;
import java.io.IOException;
import static com.codearena.judge.HostedModels.*;

final class HostedEvaluator {
 private final Judge0Client client;private final HostedQueue queue;
 HostedEvaluator(Judge0Client client,HostedQueue queue){this.client=client;this.queue=queue;}
 Evaluation evaluate(Job job,List<Test> tests)throws Exception{
  boolean run=job.mode().equals("RUN");
  if(!run&&(tests.isEmpty()||tests.size()>100))throw new IOException("Invalid case count");
  if(run){
   pulse(job);Result r=client.execute(job.language(),job.code(),job.input());pulse(job);
   String out=r.stdout()+(r.diagnostics().isBlank()?"":"\n"+r.diagnostics());
   return new Evaluation(r.verdict(),r.runtimeMs(),r.memoryKb(),null,null,out.substring(0,Math.min(out.length(),65536)).replace("\u0000",""),List.of());
  }
  List<CaseResult> results=new ArrayList<>();Long runtime=null,memory=null;int passed=0;Verdict finalVerdict=Verdict.ACCEPTED;
  for(Test test:tests){
   pulse(job);
   Result r=client.execute(job.language(),job.code(),test.input());
   pulse(job);
   Verdict v=r.verdict()==Verdict.COMPLETED?(JsonOutput.matches(test.expected(),r.stdout())?Verdict.ACCEPTED:Verdict.WRONG_ANSWER):r.verdict();
   runtime=max(runtime,r.runtimeMs());memory=max(memory,r.memoryKb());
   results.add(new CaseResult(test.id(),v,r.runtimeMs(),r.memoryKb()));
   if(v==Verdict.ACCEPTED)passed++;else{finalVerdict=v;break;}
  }
  return new Evaluation(finalVerdict,runtime,memory,passed,tests.size(),null,List.copyOf(results));
 }
 private void pulse(Job j)throws IOException{if(!queue.renew(j))throw new IOException("Evaluation lease lost");queue.heartbeat();}
 private static Long max(Long a,Long b){if(a==null)return b;if(b==null)return a;return Math.max(a,b);}
}
