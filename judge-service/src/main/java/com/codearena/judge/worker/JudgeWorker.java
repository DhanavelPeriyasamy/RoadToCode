package com.codearena.judge.worker;
import com.codearena.judge.evaluator.Evaluator;
import com.codearena.judge.model.Models.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
public final class JudgeWorker {
 private long lastPulse=0;
 private final QueueRepository queue;private final Evaluator evaluator;
 public JudgeWorker(QueueRepository queue,Evaluator evaluator){this.queue=queue;this.evaluator=evaluator;}
 public boolean once()throws Exception{
  pulse();var next=queue.claim();if(next.isEmpty())return false;Job job=next.get();
  AtomicBoolean leaseLost=new AtomicBoolean(false);
  try(var timer=Executors.newSingleThreadScheduledExecutor();var executor=Executors.newVirtualThreadPerTaskExecutor()){
   var heartbeat=timer.scheduleAtFixedRate(()->{try{if(!queue.renew(job))leaseLost.set(true);else queue.heartbeat();}catch(Exception e){leaseLost.set(true);}},20,20,TimeUnit.SECONDS);
   Future<Evaluation> task=executor.submit(()->evaluator.evaluate(job,job.mode().equals("RUN")?List.of():queue.tests(job)));
   try{
    long deadline=System.nanoTime()+TimeUnit.MINUTES.toNanos(8);
    while(true){if(leaseLost.get()||System.nanoTime()>=deadline)throw new TimeoutException("Lease or job deadline");
     try{Evaluation result=task.get(1,TimeUnit.SECONDS);if(!leaseLost.get()&&queue.finish(job,result))System.out.println("Evaluation finished: "+result.verdict());return true;}catch(TimeoutException waiting){/* recheck lease and deadline */}
    }
   }catch(Exception e){task.cancel(true);queue.retry(job);System.err.println("Evaluation infrastructure failure; retry policy applied.");if(e instanceof InterruptedException)Thread.currentThread().interrupt();return true;}
   finally{heartbeat.cancel(true);}
  }
 }
 private void pulse()throws java.sql.SQLException{long now=System.nanoTime();if(lastPulse==0||now-lastPulse>=TimeUnit.SECONDS.toNanos(20)){queue.heartbeat();lastPulse=now;}}
 public void run()throws InterruptedException{
  while(!Thread.currentThread().isInterrupted()){
   try{if(!once())Thread.sleep(1500);}
   catch(InterruptedException e){throw e;}catch(Exception e){System.err.println("Judge database or infrastructure temporarily unavailable.");Thread.sleep(5000);}
  }
 }
}
