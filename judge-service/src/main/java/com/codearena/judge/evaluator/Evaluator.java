package com.codearena.judge.evaluator;
import com.codearena.judge.compiler.Compiler;
import com.codearena.judge.executor.Executor;
import com.codearena.judge.model.Models.*;
import java.util.*;
public final class Evaluator {
 private final Compiler compiler;private final Executor executor;
 public Evaluator(Compiler compiler,Executor executor){this.compiler=compiler;this.executor=executor;}
 public Evaluation evaluate(Job job,List<Test> tests)throws Exception{
  boolean run=job.mode().equals("RUN");
  if(!run&&(tests.isEmpty()||tests.size()>100))throw new IllegalStateException("Invalid evaluation case count");
  Execution compiled=compiler.compile(job.language(),job.source());
  if(compiled.verdict()!=Verdict.COMPLETED)return new Evaluation(compiled.verdict(),compiled.runtimeMs(),run?null:0,run?null:tests.size(),run?limit(compiled.stderr()):null,List.of());
  if(run){Execution r=executor.run(job.language(),compiled.stdout(),job.customInput()==null?"":job.customInput());return new Evaluation(r.verdict(),r.runtimeMs(),null,null,limit(r.stdout()+(r.stderr().isBlank()?"":"\n"+r.stderr())),List.of());}
  List<CaseResult> results=new ArrayList<>();int passed=0;long maximum=0;Verdict overall=Verdict.ACCEPTED;
  for(Test t:tests){
   Execution r=executor.run(job.language(),compiled.stdout(),TypedIo.input(t.input(),job.inputFormat()));maximum=Math.max(maximum,r.runtimeMs());
   Verdict v=r.verdict()==Verdict.COMPLETED?((JsonOutput.matches(t.expected(),r.stdout())||(!"JSON".equals(job.inputFormat())&&TypedIo.naturalMatches(t.expected(),r.stdout())))?Verdict.ACCEPTED:Verdict.WRONG_ANSWER):r.verdict();
   results.add(new CaseResult(t.id(),v,r.runtimeMs()));if(v==Verdict.ACCEPTED)passed++;else if(overall==Verdict.ACCEPTED)overall=v;
   // Stop on the first failure; avoid multiplying resource exhaustion by all cases.
   if(v!=Verdict.ACCEPTED)break;
  }
  return new Evaluation(overall,maximum,passed,tests.size(),null,List.copyOf(results));
 }
 private static String limit(String s){return s.length()<=65536?s:s.substring(0,65536);}
}
