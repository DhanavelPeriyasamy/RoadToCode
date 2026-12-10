package com.codearena.judge.evaluator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TypedIoTest {
 @Test void convertsScalarStringAndArray(){
  assertEquals("42\n",TypedIo.input("42","TYPED_VALUE"));
  assertEquals("a b\n",TypedIo.input("\"a b\"","TYPED_VALUE"));
  assertEquals("\n",TypedIo.input("\"\"","TYPED_VALUE"));
  assertEquals("3\n1\n2\n3\n",TypedIo.input("[1,2,3]","TYPED_VALUE"));
  assertEquals("1\n2\n3\n",TypedIo.input("[1,2,3]","TYPED_TUPLE"));
  assertEquals("4\n2\n7\n11\n15\n9\n",TypedIo.input("[[2,7,11,15],9]","TYPED_TUPLE"));
  assertEquals("2\n2\n1\n0\n1\nnull\n",TypedIo.input("[[1,0],[null]]","TYPED_VALUE"));
  assertEquals("123456789012345678901234567890\n",TypedIo.input("123456789012345678901234567890","TYPED_VALUE"));
  assertEquals("[1,2]","[1,2]");assertEquals("[1,2]",TypedIo.input("[1,2]","JSON"));
 }
 @Test void comparesTypedOutputWithoutLosingPrecision(){
  assertTrue(TypedIo.naturalMatches("\"even\"","even\n"));
  assertFalse(TypedIo.naturalMatches("\"even\"","odd\n"));
  assertTrue(TypedIo.naturalMatches("true","True\n"));
  assertFalse(TypedIo.naturalMatches("false","true"));
  assertTrue(TypedIo.naturalMatches("[24691357802469135780,2]","24691357802469135780 2\n"));
  assertFalse(TypedIo.naturalMatches("[24691357802469135780,2]","24691357802469135781 2"));
  assertFalse(TypedIo.naturalMatches("[1,2]","1 2 3"));
  assertEquals("even",TypedIo.output("\"even\"","TYPED_VALUE"));
 }
}
