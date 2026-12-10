package com.codearena.browser;
import java.io.*;
import java.util.jar.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

/** Distributes fixed compiler bridge assets. Does not accept source code or execute programs. */
@RestController
public class BrowserJavaAssets {
 @GetMapping(value="/browser-java/bridge.jar",produces="application/java-archive")
 public ResponseEntity<byte[]> bridge() throws IOException {
  var bytes=new ByteArrayOutputStream();
  try(var jar=new JarOutputStream(bytes)){
   for(String name:new String[]{"com/codearena/browser/BrowserJavaBridge.class","com/codearena/browser/BrowserJavaBridge$Bounded.class"}){
    try(var stream=BrowserJavaAssets.class.getClassLoader().getResourceAsStream(name)){
     if(stream==null)throw new IOException("Browser bridge asset unavailable");
     jar.putNextEntry(new JarEntry(name));stream.transferTo(jar);jar.closeEntry();
    }
   }
  }
  return ResponseEntity.ok().cacheControl(CacheControl.maxAge(java.time.Duration.ofHours(1))).body(bytes.toByteArray());
 }
}
