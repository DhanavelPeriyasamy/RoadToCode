import {test,expect} from '@playwright/test';
test.describe.configure({mode:'default'});
const cases=[
 ['python','n=int(input()); print(n*2)','21'],
 ['javascript','const fs=require("fs"); console.log(Number(fs.readFileSync(0,"utf8"))*2);','21'],
 ['cpp','#include <iostream>\nint main(){int n;std::cin>>n;std::cout<<n*2;return 0;}','21'],
 ['java','import java.util.*; public class Main { public static void main(String[] args){System.out.println(new Scanner(System.in).nextInt()*2);} }','21']
];
for(const [language,source,input] of cases)test(language+' runs source and stdin in the browser',async({page})=>{
 test.setTimeout(240000);
 page.on('console',m=>{if(m.type()==='error'||m.text().startsWith('RoadToCode Java:'))console.log(language+' browser: '+m.text().slice(0,500));});
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');
 await page.waitForFunction(()=>typeof window.runPractice==='function');
 expect(await page.evaluate(()=>crossOriginIsolated)).toBe(true);
 const r=await page.evaluate(([l,s,i])=>window.runPractice(l,s,i),[language,source,input]);
 console.log(language,JSON.stringify(r));
 expect(r.status,r.stderr).toBe('COMPLETED');expect(r.stdout.trim()).toBe('42');
});
test('can stop a non-terminating JavaScript program',async({page})=>{
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');
 await page.waitForFunction(()=>typeof window.stopPractice==='function');
 expect((await page.evaluate(()=>window.stopPractice())).status).toBe('STOPPED');
});

test('Python handles blank input and reports runtime errors',async({page})=>{
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');await page.waitForFunction(()=>typeof window.runPractice==='function');
 const a=await page.evaluate(()=>window.runPractice('python','print("hello")',''));expect(a.status,a.stderr).toBe('COMPLETED');expect(a.stdout.trim()).toBe('hello');
 const b=await page.evaluate(()=>window.runPractice('python','raise ValueError("invalid")',''));expect(b.status).toBe('RUNTIME_ERROR');expect(b.stderr).toContain('ValueError');
});
test('C++ reports compilation diagnostics',async({page})=>{
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');await page.waitForFunction(()=>typeof window.runPractice==='function');
 const r=await page.evaluate(()=>window.runPractice('cpp','int main() { broken syntax }',''));expect(r.status,r.stderr).toBe('COMPILATION_ERROR');expect(r.stderr).toContain('error');
});
test('JavaScript reads JSON and handles exact BigInt arithmetic',async({page})=>{
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');await page.waitForFunction(()=>typeof window.runPractice==='function');
 const r=await page.evaluate(()=>window.runPractice('javascript','console.log((BigInt(require("fs").readFileSync(0,"utf8"))*2n).toString())','12345678901234567890'));expect(r.status,r.stderr).toBe('COMPLETED');expect(r.stdout.trim()).toBe('24691357802469135780');
});

test('real local output is marked correct or wrong against each public case',async({page})=>{
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');await page.waitForFunction(()=>typeof window.checkPractice==='function');
 const r=await page.evaluate(()=>window.checkPractice('javascript','console.log(Number(require("fs").readFileSync(0,"utf8"))*2)',[{label:'Case 1',input:'2',expected:'4'},{label:'Case 2',input:'3',expected:'9'}]));
 expect(r.passed).toBe(1);expect(r.total).toBe(2);expect(r.cases.map(c=>c.verdict)).toEqual(['CORRECT','WRONG_ANSWER']);expect(r.cases[1].execution.stdout.trim()).toBe('6');
});

test('native readline validates all five public cases',async({page})=>{
 await page.goto('http://127.0.0.1:5173/tests/browser-harness.html');await page.waitForFunction(()=>typeof window.checkPractice==='function');
 const r=await page.evaluate(()=>window.checkPractice('javascript',"const n=Number(readline()); console.log(n%2===0?'even':'odd');",[0,1,2,3,-4].map((n,i)=>({label:'Case '+(i+1),input:n+'\n',expected:n%2===0?'"even"':'"odd"',natural:true}))));
 expect(r.passed).toBe(5);expect(r.total).toBe(5);expect(r.cases.every(c=>c.verdict==='CORRECT')).toBe(true);
});
