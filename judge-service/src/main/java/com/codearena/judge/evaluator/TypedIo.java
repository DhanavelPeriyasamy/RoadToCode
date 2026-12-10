package com.codearena.judge.evaluator;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.util.*;
// Preserve stored test values; convert only at the execution boundary.
public final class TypedIo {
 private static final ObjectMapper JSON=JsonMapper.builder().enable(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS,DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS,DeserializationFeature.FAIL_ON_TRAILING_TOKENS).enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
 static {JSON.getFactory().setStreamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(100).maxNumberLength(2048).maxStringLength(65536).build());}
 private TypedIo(){}
 public static String format(String description){
  if(!description.contains("Read one JSON value from standard input."))return "JSON";
  return description.lines().anyMatch(line->line.startsWith("Input: ["))?"TYPED_TUPLE":"TYPED_VALUE";
 }
 public static String input(String stored,String format){
  if("JSON".equals(format))return stored;
  try{JsonNode n=JSON.readTree(stored);if(n==null)throw new IllegalArgumentException("Missing input");
   List<String> lines=new ArrayList<>();
   if("TYPED_TUPLE".equals(format)){if(!n.isArray())throw new IllegalArgumentException("Tuple input must be an array");for(JsonNode child:n)append(child,lines);}
   else append(n,lines);
   return String.join("\n",lines)+"\n";
  }catch(Exception e){throw new IllegalArgumentException("Invalid typed case",e);}
 }
 private static void append(JsonNode n,List<String> lines){
  if(n.isArray()){lines.add(Integer.toString(n.size()));for(JsonNode child:n)append(child,lines);}
  else if(n.isTextual()){String s=n.textValue();if(s.indexOf('\n')>=0||s.indexOf('\r')>=0)throw new IllegalArgumentException("Input strings must occupy one line");lines.add(s);}
  else if(n.isValueNode())lines.add(n.toString());
  else throw new IllegalArgumentException("Unsupported input value");
 }
 public static String output(String stored,String format){
  if("JSON".equals(format))return stored;
  try{JsonNode n=JSON.readTree(stored);return n!=null&&n.isTextual()?n.textValue():stored;}catch(Exception e){return stored;}
 }
 public static boolean naturalMatches(String expected,String actual){
  try{JsonNode e=JSON.readTree(expected);if(e==null)return false;
   if(e.isTextual()){String text=e.textValue();return actual.equals(text)||actual.equals(text+"\n")||actual.equals(text+"\r\n");}
   if(e.isBoolean())return actual.strip().equalsIgnoreCase(e.asText());
   if(e.isNull())return actual.strip().equals("null")||actual.strip().equals("None");
   if(e.isArray()&&e.size()>0){for(JsonNode n:e)if(!n.isNumber()&&!n.isBoolean()&&!n.isNull())return false;
    String[] tokens=actual.strip().split("\\s+");if(tokens.length!=e.size())return false;
    for(int i=0;i<tokens.length;i++){JsonNode n=e.get(i);String token=tokens[i];if(n.isBoolean()){if(!token.equalsIgnoreCase(n.asText()))return false;}else if(n.isNull()){if(!token.equals("null")&&!token.equals("None"))return false;}else{JsonNode a=JSON.readTree(token);if(a==null||!a.isNumber()||n.decimalValue().compareTo(a.decimalValue())!=0)return false;}}
    return true;
   }
  }catch(Exception ignored){}
  return false;
 }
}
