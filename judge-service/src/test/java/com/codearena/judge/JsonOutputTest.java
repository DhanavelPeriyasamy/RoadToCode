package com.codearena.judge;
import com.codearena.judge.evaluator.JsonOutput;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JsonOutputTest {
 @Test void exactLargeIntegers(){assertTrue(JsonOutput.matches("620448401733239439360000","620448401733239439360000"));assertFalse(JsonOutput.matches("620448401733239439360000","620448401733239439360001"));}
 @Test void structure(){assertTrue(JsonOutput.matches("[1,true,null,\"a  b\"]"," [1, true, null, \"a  b\"] "));assertFalse(JsonOutput.matches("[1,2]","[2,1]"));assertFalse(JsonOutput.matches("\"a  b\"","\"a b\""));assertFalse(JsonOutput.matches("true","true false"));}
 @Test void objects(){assertTrue(JsonOutput.matches("{\"a\":1,\"b\":2}","{\"b\":2,\"a\":1.0}"));assertFalse(JsonOutput.matches("{\"a\":1}","{\"a\":2,\"a\":1}"));}
 @Test void legacy(){assertTrue(JsonOutput.matches("0 1","0 1\n"));}
}
