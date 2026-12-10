package com.codearena.browser;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;
import javax.tools.ToolProvider;

/** Shipped as bytecode to the browser. Never invoked by any backend HTTP endpoint. */
public final class BrowserJavaBridge {
 private static final int LIMIT=65536;
 private static final class Bounded extends OutputStream {
  final ByteArrayOutputStream bytes=new ByteArrayOutputStream();
  boolean overflow=false;
  @Override public void write(int b){if(bytes.size()<LIMIT)bytes.write(b);else overflow=true;}
  @Override public void write(byte[] b,int off,int len){int n=Math.min(len,LIMIT-bytes.size());if(n>0)bytes.write(b,off,n);if(n<len)overflow=true;}
  String encoded(){return Base64.getEncoder().encodeToString(bytes.toByteArray());}
 }
 public static String run(String source,String input){
  Bounded out=new Bounded(),err=new Bounded();String status="COMPLETED";
  if(source==null||input==null||source.getBytes(StandardCharsets.UTF_8).length>LIMIT||input.getBytes(StandardCharsets.UTF_8).length>LIMIT)return "UNAVAILABLE\n\n";
  var oldIn=System.in;var oldOut=System.out;var oldErr=System.err;
  Path dir=null;
  try(var stdout=new PrintStream(out,true,StandardCharsets.UTF_8);var stderr=new PrintStream(err,true,StandardCharsets.UTF_8)){
   var compiler=ToolProvider.getSystemJavaCompiler();
   if(compiler==null){stderr.println("The browser JDK compiler is unavailable.");status="UNAVAILABLE";}
   else{
    dir=Files.createTempDirectory("rtc-java-");
    Path file=dir.resolve("Main.java");Files.writeString(file,source,StandardCharsets.UTF_8);
    int code=compiler.run(null,stdout,stderr,"-proc:none","-encoding","UTF-8","-d",dir.toString(),file.toString());
    if(code!=0)status="COMPILATION_ERROR";
    else{
     System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));System.setOut(stdout);System.setErr(stderr);
     try(var loader=new URLClassLoader(new java.net.URL[]{dir.toUri().toURL()},BrowserJavaBridge.class.getClassLoader())){
      loader.loadClass("Main").getMethod("main",String[].class).invoke(null,(Object)new String[0]);
     }catch(InvocationTargetException ex){status="RUNTIME_ERROR";ex.getCause().printStackTrace(stderr);}
    }
   }
  }catch(Throwable ex){status="RUNTIME_ERROR";try(var stderr=new PrintStream(err,true,StandardCharsets.UTF_8)){ex.printStackTrace(stderr);}}
  finally{
   System.setIn(oldIn);System.setOut(oldOut);System.setErr(oldErr);
   if(dir!=null)try(var files=Files.walk(dir)){for(var p:files.sorted(java.util.Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}catch(IOException ignored){}
  }
  if(out.overflow||err.overflow)status="OUTPUT_LIMIT";
  return status+"\n"+out.encoded()+"\n"+err.encoded();
 }
}
