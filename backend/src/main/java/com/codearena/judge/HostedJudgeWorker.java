package com.codearena.judge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.*;
import static com.codearena.judge.HostedModels.*;

@Component
@ConditionalOnProperty(name="roadtocode.judge0.enabled",havingValue="true")
public class HostedJudgeWorker {
 private static final Logger log=LoggerFactory.getLogger(HostedJudgeWorker.class);
 private final HostedQueue queue;private final Judge0Client client;private final HostedEvaluator evaluator;private final int limit;
 private long verifiedAt=0,pauseUntil=0;
 public HostedJudgeWorker(JdbcClient db,PlatformTransactionManager tm,
  @Value("${roadtocode.judge0.api-key}") String key,
  @Value("${roadtocode.judge0.daily-case-limit}") int limit,
  @Value("${roadtocode.judge0.java-id}") int javaId,
  @Value("${roadtocode.judge0.python-id}") int pythonId,
  @Value("${roadtocode.judge0.cpp-id}") int cppId,
  @Value("${roadtocode.judge0.javascript-id}") int jsId){
  if(limit<100||limit>100000)throw new IllegalArgumentException("JUDGE0_DAILY_CASE_LIMIT must be between 100 and 100000");
  this.limit=limit;queue=new HostedQueue(db,new TransactionTemplate(tm));
  client=new Judge0Client(key,Map.of("java",javaId,"python",pythonId,"cpp",cppId,"javascript",jsId));evaluator=new HostedEvaluator(client,queue);
 }
 @Scheduled(fixedDelay=3000,initialDelay=5000)
 public void tick(){
  if(System.nanoTime()<pauseUntil)return;
  Job job=null;
  try{
   long now=System.nanoTime();
   if(verifiedAt==0||now-verifiedAt>Duration.ofMinutes(10).toNanos()){client.verifyLanguages();verifiedAt=now;}
   var next=queue.claim();
   if(next.isEmpty()){queue.heartbeat();return;}
   job=next.get();
   boolean run=job.mode().equals("RUN");
   List<Test> tests=run?List.of():queue.tests(job);
   int count=run?1:tests.size();
   if(count<1||count>100){queue.finish(job,new Evaluation(Verdict.INTERNAL_ERROR,null,null,null,null,null,List.of()));return;}
   if(!queue.reserve(count,limit)){queue.release(job);pauseUntil=System.nanoTime()+Duration.ofMinutes(1).toNanos();log.warn("Hosted judge daily reservation limit reached; queue preserved");return;}
   queue.heartbeat();
   Evaluation result=evaluator.evaluate(job,tests);
   if(queue.finish(job,result))log.info("Hosted evaluation finished: {}",result.verdict());
  }catch(Exception ex){
   // Do not automatically resubmit an uncertain remote operation: it may have been billed.
   if(job!=null)try{queue.finish(job,new Evaluation(Verdict.INTERNAL_ERROR,null,null,null,null,job.mode().equals("RUN")?"Execution provider unavailable. Please try again later.":null,List.of()));}catch(Exception ignored){/* lease recovery handles database failures */}
   verifiedAt=0;pauseUntil=System.nanoTime()+Duration.ofMinutes(2).toNanos();
   log.warn("Hosted judge temporarily unavailable; verify provider credentials, limits and connectivity. Failure type: {}",ex.getClass().getSimpleName());
   if(ex instanceof InterruptedException)Thread.currentThread().interrupt();
  }
 }
}
