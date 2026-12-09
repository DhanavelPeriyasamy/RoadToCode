package com.codearena.judge.evaluator;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.json.JsonMapper;
public final class JsonOutput {
 private static final ObjectMapper JSON=JsonMapper.builder()
  .enable(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS,DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS,DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
  .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
 static {JSON.getFactory().setStreamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(100).maxNumberLength(2048).maxStringLength(65536).build());}
 private JsonOutput(){}
 public static boolean matches(String expected,String actual){
  try{JsonNode e=JSON.readTree(expected);if(e==null)return false;
   try{JsonNode a=JSON.readTree(actual);return a!=null&&equal(e,a);}catch(Exception badOutput){return false;}
  }catch(Exception oldNonJson){return expected.strip().equals(actual.strip());}
 }
 private static boolean equal(JsonNode a,JsonNode b){
  if(a.isNumber()&&b.isNumber())return a.decimalValue().compareTo(b.decimalValue())==0;
  if(a.isArray()&&b.isArray()){if(a.size()!=b.size())return false;for(int i=0;i<a.size();i++)if(!equal(a.get(i),b.get(i)))return false;return true;}
  if(a.isObject()&&b.isObject()){if(a.size()!=b.size())return false;var fields=a.fieldNames();while(fields.hasNext()){String k=fields.next();if(!b.has(k)||!equal(a.get(k),b.get(k)))return false;}return true;}
  return a.equals(b);
 }
}
