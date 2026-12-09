package com.codearena.judge.sandbox;
import com.codearena.judge.model.Models.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Host-side trusted Docker controller. User bytes are never shell arguments or host files. */
public final class DockerSandbox {
 private static final String LABEL="com.roadtocode.execution=true";
 private final String runtime;
 public DockerSandbox(String runtime,boolean trustedTestsOnly){
  if(!"runsc".equals(runtime)&&!(trustedTestsOnly&&"runc".equals(runtime)))throw new IllegalArgumentException("Public execution requires the runsc runtime");
  this.runtime=runtime;
 }
 public void verify() throws Exception {
  String result=control(List.of("docker","info","--format","{{json .Runtimes}}"),15);
  if(!result.contains("\""+runtime+"\""))throw new IOException("Required sandbox runtime unavailable");
  for(Language language:Language.values())control(List.of("docker","image","inspect",image(language),"--format","{{.Id}}"),10);
 }
 private String image(Language lang){return "roadtocode-exec-"+lang.name()+":1";}
 private String control(List<String> args,int seconds) throws Exception{
  Process p=new ProcessBuilder(args).redirectErrorStream(true).start();
  try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
   var bytes=pool.submit(()->p.getInputStream().readNBytes(65536));
   try{if(!p.waitFor(seconds,TimeUnit.SECONDS)){p.destroyForcibly();throw new IOException("Docker control timeout");}
    String result=new String(bytes.get(2,TimeUnit.SECONDS),StandardCharsets.UTF_8);if(p.exitValue()!=0)throw new IOException("Docker control operation failed");return result.trim();
   }finally{if(p.isAlive())p.destroyForcibly();p.getInputStream().close();}
  }
 }
 public Execution execute(Language language,String stage,byte[] stdin,int seconds,int cap) throws Exception {
  if(!Set.of("compile","run").contains(stage))throw new IllegalArgumentException("Invalid stage");
  String name="rtc-exec-"+UUID.randomUUID();boolean compile=stage.equals("compile");
  String memory=compile?"512m":"256m";
  List<String> args=new ArrayList<>(List.of("docker","create","--name",name,"--label",LABEL,"--runtime",runtime,"--pull","never","--network","none","--ipc","none","--read-only","--cap-drop","ALL","--security-opt","no-new-privileges","--user","10001:10001","--pids-limit","64","--cpus","1.0","--memory",memory,"--memory-swap",memory,"--ulimit","nofile=128:128","--ulimit","fsize=16777216:16777216","--ulimit","core=0:0","--tmpfs","/work:rw,exec,nosuid,nodev,size=64m,mode=1777","--tmpfs","/tmp:rw,noexec,nosuid,nodev,size=32m,mode=1777","--log-driver","none","--init","-i",image(language),stage));
  try{
   control(args,15);
   long start=System.nanoTime();Process p=new ProcessBuilder("docker","start","-ai",name).start();AtomicBoolean overflow=new AtomicBoolean(false);
   try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
    var out=pool.submit(()->readBounded(p.getInputStream(),cap,overflow));var err=pool.submit(()->readBounded(p.getErrorStream(),65536,overflow));
    var writer=pool.submit(()->{try(var stream=p.getOutputStream()){stream.write(stdin);stream.flush();}catch(IOException ignored){}});
    boolean timeout=false;long deadline=start+TimeUnit.SECONDS.toNanos(seconds);
    try{while(p.isAlive()&&!overflow.get()){if(System.nanoTime()>=deadline){timeout=true;break;}p.waitFor(25,TimeUnit.MILLISECONDS);}
     long elapsed=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);
     if(timeout||overflow.get()){p.destroyForcibly();control(List.of("docker","rm","-f",name),15);return new Execution(overflow.get()?Verdict.OUTPUT_LIMIT_EXCEEDED:Verdict.TIME_LIMIT_EXCEEDED,"","",elapsed);}
     String stdout=out.get(3,TimeUnit.SECONDS),stderr=err.get(3,TimeUnit.SECONDS);writer.get(3,TimeUnit.SECONDS);
     if(overflow.get())return new Execution(Verdict.OUTPUT_LIMIT_EXCEEDED,"","",elapsed);
     String state=control(List.of("docker","inspect","--format","{{.State.Status}}|{{.State.OOMKilled}}|{{.State.ExitCode}}|{{.State.Error}}",name),10);
     String[] fields=state.split("\\|",-1);
     if(fields.length!=4||!fields[0].equals("exited")||!fields[3].isEmpty())throw new IOException("Sandbox failed to start or exit cleanly");
     int code=Integer.parseInt(fields[2]);if(p.exitValue()!=code)throw new IOException("Docker attach failed");
     Verdict verdict=fields[1].equals("true")?Verdict.MEMORY_LIMIT_EXCEEDED:code==0?Verdict.COMPLETED:compile?Verdict.COMPILATION_ERROR:code==124?Verdict.TIME_LIMIT_EXCEEDED:Verdict.RUNTIME_ERROR;
     return new Execution(verdict,stdout,stderr,elapsed);
    }finally{if(p.isAlive())p.destroyForcibly();p.getInputStream().close();p.getErrorStream().close();p.getOutputStream().close();}
   }
  }finally{try{control(List.of("docker","rm","-f",name),15);}catch(Exception ignored){/* host janitor reaps stale named containers */}}
 }
 private static String readBounded(InputStream stream,int cap,AtomicBoolean overflow)throws IOException{
  ByteArrayOutputStream output=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;
  while((n=stream.read(buffer))!=-1){if(output.size()+n>cap){overflow.set(true);break;}output.write(buffer,0,n);}
  return output.toString(StandardCharsets.UTF_8);
 }
}
