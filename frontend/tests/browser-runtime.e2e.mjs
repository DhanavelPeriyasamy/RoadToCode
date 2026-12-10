import {test,expect} from '@playwright/test';
test.describe.configure({mode:'serial'});
const cases=[
 ['python','n=int(input()); print(n*2)','21'],
 ['javascript','const fs=require("fs"); console.log(Number(fs.readFileSync(0,"utf8"))*2);','21'],
 ['cpp','#include <iostream>\nint main(){int n;std::cin>>n;std::cout<<n*2;return 0;}','21'],
 ['java','import java.util.*; public class Main { public static void main(String[] args){System.out.println(new Scanner(System.in).nextInt()*2);} }','21']
];
for(const [language,source,input] of cases)test(language+' runs source and stdin in the browser',async({page})=>{
 test.setTimeout(240000);
 page.on('console',m=>{if(m.type()==='error')console.log(language+' browser: '+m.text().slice(0,500));});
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
