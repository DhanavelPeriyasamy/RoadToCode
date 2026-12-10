import type { Language, Example } from '../types';
import type { PracticeResult } from './browserRunner';

// Parse JSON without converting numeric tokens to binary floating point.
// All numeric forms are normalized to signed coefficient * 10^exponent.
type Value=null|boolean|string|{number:string}|{array:Value[]}|{object:Map<string,Value>};
function parse(text:string):Value{
 if(text.length>65536)throw new Error('JSON too large');
 let i=0;
 const white=()=>{while(i<text.length&&/[ \t\r\n]/.test(text[i]))i++;};
 const fail=():never=>{throw new Error('Invalid JSON');};
 function str():string{
  const start=i++;while(i<text.length){const c=text[i++];if(c==='\\'){i++;continue;}if(c==='"')return JSON.parse(text.slice(start,i)) as string;}return fail();
 }
 function value(depth:number):Value{
  if(depth>100)throw new Error('JSON too deep');white();const c=text[i];
  if(c==='"')return str();
  if(c==='['){i++;white();const a:Value[]=[];if(text[i]===']'){i++;return {array:a};}for(;;){a.push(value(depth+1));white();if(text[i]===']'){i++;return {array:a};}if(text[i++]!==',')fail();}}
  if(c==='{'){i++;white();const m=new Map<string,Value>();if(text[i]==='}'){i++;return {object:m};}for(;;){white();if(text[i]!=='"')fail();const k=str();if(m.has(k))fail();white();if(text[i++]!==':')fail();m.set(k,value(depth+1));white();if(text[i]==='}'){i++;return {object:m};}if(text[i++]!==',')fail();}}
  for(const [literal,v] of [['true',true],['false',false],['null',null]] as const){if(text.startsWith(literal,i)){i+=literal.length;return v;}}
  const re=/-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?/y;re.lastIndex=i;const hit=re.exec(text);if(!hit)return fail();
  const raw=hit[0];i=re.lastIndex;if(raw.length>2048)throw new Error('Number too long');
  const [mantissa,exponent='0']=raw.toLowerCase().split('e');const sign=mantissa.startsWith('-')?'-':'';const [integer,fraction='']=mantissa.replace(/^-/,'').split('.');
  let digits=(integer+fraction).replace(/^0+/,'');if(!digits)return {number:'0'};
  const clean=digits.replace(/0+$/,'');const power=BigInt(exponent)-BigInt(fraction.length)+BigInt(digits.length-clean.length);
  return {number:sign+clean+'e'+power.toString()};
 }
 const v=value(0);white();if(i!==text.length)fail();return v;
}
function equal(a:Value,b:Value):boolean{
 if(a===null||b===null||typeof a!=='object'||typeof b!=='object')return a===b;
 if('number' in a)return 'number' in b&&a.number===b.number;
 if('array' in a)return 'array' in b&&a.array.length===b.array.length&&a.array.every((v,i)=>equal(v,b.array[i]));
 return 'object' in b&&a.object.size===b.object.size&&[...a.object].every(([k,v])=>b.object.has(k)&&equal(v,b.object.get(k)!));
}
export function matchesOutput(expected:string,actual:string):boolean{
 let want:Value;
 try{want=parse(expected);}catch{return expected.trim()===actual.trim();}
 try{return equal(want,parse(actual));}catch{return false;}
}
export function naturalMatches(expected:string,actual:string):boolean{
 try{
  const e=parse(expected);
  if(typeof e==='string')return actual===e||actual===e+'\n'||actual===e+'\r\n';
  if(typeof e==='boolean')return actual.trim().toLowerCase()===String(e);
  if(e===null)return ['null','None'].includes(actual.trim());
  if(typeof e==='object'&&'array' in e&&e.array.length&&e.array.every(v=>v===null||typeof v==='boolean'||(typeof v==='object'&&v!==null&&'number' in v))){
   const tokens=actual.trim().split(/\s+/);if(tokens.length!==e.array.length)return false;
   return e.array.every((v,i)=>{if(v===null)return ['null','None'].includes(tokens[i]);if(typeof v==='boolean')return tokens[i].toLowerCase()===String(v);try{return equal(v,parse(tokens[i]));}catch{return false;}});
  }
 }catch{/* legacy text is compared separately */}
 return false;
}
export type PracticeCase={label:string,input:string,expected:string|null,natural?:boolean,displayExpected?:string};
export type CaseVerdict=PracticeResult['status']|'CORRECT'|'WRONG_ANSWER';
export type CheckedCase=PracticeCase & {execution:PracticeResult,verdict:CaseVerdict};
export type PracticeReport={cases:CheckedCase[],total:number,checked:number,passed:number,elapsedMs:number,stopped:boolean};
export function checkResult(test:PracticeCase,execution:PracticeResult):CheckedCase{
 const verdict=execution.status==='COMPLETED'&&test.expected!==null?((matchesOutput(test.expected,execution.stdout)||(test.natural&&naturalMatches(test.expected,execution.stdout)))?'CORRECT':'WRONG_ANSWER'):execution.status;
 return {...test,execution,verdict};
}
export function selectedCase(examples:Example[],input:string,selected:number|null,customExpected:string|null):PracticeCase{
 // Only automatically reuse a known answer if the actual input is identical.
 const index=selected!==null&&examples[selected]?.input===input?selected:examples.findIndex(e=>e.input===input);
 if(index>=0&&examples[index])return {label:'Case '+(index+1),input,expected:examples[index].output};
 return {label:'Custom input',input,expected:customExpected};
}
export async function validateCases(language:Language,source:string,tests:PracticeCase[],signal:AbortSignal,execute:(language:Language,source:string,input:string,signal:AbortSignal)=>Promise<PracticeResult>,onProgress?:(report:PracticeReport)=>void):Promise<PracticeReport>{
 const start=performance.now();const cases:CheckedCase[]=[];
 const snapshot=():PracticeReport=>({cases:[...cases],total:tests.length,checked:cases.filter(c=>c.verdict==='CORRECT'||c.verdict==='WRONG_ANSWER').length,passed:cases.filter(c=>c.verdict==='CORRECT').length,elapsedMs:Math.round(performance.now()-start),stopped:signal.aborted});
 for(const test of tests){
  if(signal.aborted)break;
  let execution:PracticeResult;
  try{execution=await execute(language,source,test.input,signal);}catch(e){execution={status:signal.aborted?'STOPPED':'UNAVAILABLE',stdout:'',stderr:e instanceof Error?e.message:'Execution failed.',elapsedMs:0};}
  const checked=checkResult(test,execution);cases.push(checked);onProgress?.(snapshot());
  // Infrastructure errors or failed compilation apply to the whole batch; do not repeat them.
  if(['STOPPED','UNAVAILABLE','COMPILATION_ERROR'].includes(execution.status))break;
 }
 return snapshot();
}
