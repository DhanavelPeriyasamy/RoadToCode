import {describe,it,expect,vi} from 'vitest';
import {matchesOutput,naturalMatches,checkResult,selectedCase,validateCases} from '../src/services/practiceValidation';
import type { PracticeResult } from '../src/services/browserRunner';
const completed=(stdout:string):PracticeResult=>({status:'COMPLETED',stdout,stderr:'',elapsedMs:1});
describe('practice output comparison',()=>{
 it('compares exact large integers and decimals',()=>{expect(matchesOutput('24691357802469135780','24691357802469135781')).toBe(false);expect(matchesOutput('1.200e3','1200')).toBe(true);expect(matchesOutput('0.10000000000000000001','0.1')).toBe(false);expect(matchesOutput('-0','0.0')).toBe(true);});
 it('compares nested values and preserves array ordering',()=>{expect(matchesOutput('{"a":[1,true],"b":"x"}','{"b":"x","a":[1.0,true]}')).toBe(true);expect(matchesOutput('[1,2]','[2,1]')).toBe(false);expect(matchesOutput('"1"','1')).toBe(false);});
 it('rejects extra output, duplicate keys and invalid JSON',()=>{expect(matchesOutput('42','Answer: 42')).toBe(false);expect(matchesOutput('42','42\n43')).toBe(false);expect(matchesOutput('{"a":1}','{"a":1,"a":1}')).toBe(false);expect(matchesOutput('true','TRUE')).toBe(false);});
 it('supports legacy plain text and whitespace',()=>{expect(matchesOutput('Even','Even\n')).toBe(true);expect(matchesOutput('Even','Odd')).toBe(false);});
 it('never validates failed execution as correct',()=>{const t={label:'Case 1',input:'2',expected:'4'};expect(checkResult(t,completed('4\n')).verdict).toBe('CORRECT');expect(checkResult(t,completed('5')).verdict).toBe('WRONG_ANSWER');expect(checkResult(t,{...completed('4'),status:'RUNTIME_ERROR'}).verdict).toBe('RUNTIME_ERROR');expect(checkResult({...t,expected:null},completed('4')).verdict).toBe('COMPLETED');});
 it('does not reuse expected answers for changed input',()=>{const ex=[{input:'2',output:'4'}];expect(selectedCase(ex,'3',0,null).expected).toBeNull();expect(selectedCase(ex,'2',null,null).expected).toBe('4');expect(selectedCase(ex,'3',null,'6').expected).toBe('6');});
 it('checks each public case and reports exact totals',async()=>{const execute=vi.fn().mockResolvedValueOnce(completed('4')).mockResolvedValueOnce(completed('9'));const r=await validateCases('python','code',[{label:'Case 1',input:'2',expected:'4'},{label:'Case 2',input:'3',expected:'6'}],new AbortController().signal,execute);expect(r.passed).toBe(1);expect(r.checked).toBe(2);expect(r.total).toBe(2);expect(r.cases[1].verdict).toBe('WRONG_ANSWER');expect(execute).toHaveBeenCalledTimes(2);});
 it('stops batch after compiler failure',async()=>{const execute=vi.fn().mockResolvedValue({...completed(''),status:'COMPILATION_ERROR'});const r=await validateCases('cpp','code',[{label:'1',input:'',expected:'1'},{label:'2',input:'',expected:'2'}],new AbortController().signal,execute);expect(r.passed).toBe(0);expect(r.cases.length).toBe(1);expect(execute).toHaveBeenCalledTimes(1);});
});

describe('native practice output',()=>{
 it('accepts native strings, boolean and flat numeric arrays',()=>{
  expect(naturalMatches('"even"','even\n')).toBe(true);expect(naturalMatches('"even"','odd\n')).toBe(false);
  expect(naturalMatches('true','True\n')).toBe(true);expect(naturalMatches('false','true')).toBe(false);
  expect(naturalMatches('[24691357802469135780,2]','24691357802469135780 2')).toBe(true);
  expect(naturalMatches('[24691357802469135780,2]','24691357802469135781 2')).toBe(false);
  expect(naturalMatches('[1,2]','1 2 3')).toBe(false);
 });
 it('uses native output only for typed cases',()=>{
  expect(checkResult({label:'1',input:'2',expected:'"even"',natural:true},completed('even\n')).verdict).toBe('CORRECT');
  expect(checkResult({label:'1',input:'2',expected:'"even"'},completed('even\n')).verdict).toBe('WRONG_ANSWER');
 });
});
