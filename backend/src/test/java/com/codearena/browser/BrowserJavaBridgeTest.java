package com.codearena.browser;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.io.ByteArrayInputStream;
import java.util.jar.JarInputStream;
import static org.junit.jupiter.api.Assertions.*;
class BrowserJavaBridgeTest {
 @Test void bridgeCompilesAndReadsInput(){
  String[] r=BrowserJavaBridge.run("import java.util.*; public class Main{public static void main(String[] a){System.out.println(new Scanner(System.in).nextInt()*2);}}","21").split("\n",-1);
  assertEquals("COMPLETED",r[0]);assertEquals("42",new String(Base64.getDecoder().decode(r[1]),StandardCharsets.UTF_8).trim());
 }
 @Test void bridgeReportsCompileError(){assertTrue(BrowserJavaBridge.run("not valid java","").startsWith("COMPILATION_ERROR\n"));}
 @Test void staticJarHasOnlyBridgeClasses()throws Exception{
  var response=new BrowserJavaAssets().bridge();try(var jar=new JarInputStream(new ByteArrayInputStream(response.getBody()))){assertEquals("com/codearena/browser/BrowserJavaBridge.class",jar.getNextJarEntry().getName());assertEquals("com/codearena/browser/BrowserJavaBridge$Bounded.class",jar.getNextJarEntry().getName());assertNull(jar.getNextJarEntry());}
 }
}
