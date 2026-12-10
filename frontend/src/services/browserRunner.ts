import type { Language } from '../types';
export type PracticeResult={status:'COMPLETED'|'COMPILATION_ERROR'|'RUNTIME_ERROR'|'TIMEOUT'|'STOPPED'|'UNAVAILABLE'|'OUTPUT_LIMIT',stdout:string,stderr:string,elapsedMs:number};
const max=65536;
const javaOrigin=(import.meta.env.VITE_JAVA_RUNNER_URL||import.meta.env.VITE_API_URL||(import.meta.env.DEV?'http://localhost:8080':'https://roadtocode-um21.onrender.com')).trim().replace(/\/$/,'');
function result(status:PracticeResult['status'],stdout='',stderr='',started=performance.now()):PracticeResult{return {status,stdout:stdout.slice(0,max),stderr:stderr.slice(0,max),elapsedMs:Math.round(performance.now()-started)};}
export async function runBrowser(language:Language,source:string,input:string,signal:AbortSignal):Promise<PracticeResult>{
 const started=performance.now();
 if(signal.aborted)return result('STOPPED');
 if(new TextEncoder().encode(source).length>max||new TextEncoder().encode(input).length>max)return result('UNAVAILABLE','','Source and input must each be within 64 KiB.');
 try{
  if(language==='java')return await runJava(source,input,signal,started);
  if(!crossOriginIsolated||typeof SharedArrayBuffer==='undefined')return result('UNAVAILABLE','','Browser isolation is required. Open RoadToCode directly in a recent desktop browser.');
  const {runWasi}=await import('./wasiRunner');
  return await runWasi(language,source,input,signal,started);
 }catch(e){return result(signal.aborted?'STOPPED':'UNAVAILABLE','',e instanceof Error?e.message:'Runtime could not load.',started);}
}
function runJava(source:string,input:string,signal:AbortSignal,started:number):Promise<PracticeResult>{
 return new Promise(resolve=>{
  const origin=new URL(javaOrigin).origin;
  if(origin===location.origin){resolve(result('UNAVAILABLE','','Java runner must be on the separate backend origin.',started));return;}
  const frame=document.createElement('iframe');frame.title='Isolated Java execution';frame.style.cssText='position:fixed;width:1px;height:1px;left:-10000px;top:0;border:0;';frame.setAttribute('aria-hidden','true');
  frame.sandbox.add('allow-scripts','allow-same-origin');frame.allow='cross-origin-isolated';frame.referrerPolicy='no-referrer';
  // Chromium supports credentialless frames; no application credentials are sent to the runner.
  frame.setAttribute('credentialless','');
  const nonce=crypto.randomUUID();
  let done=false,ready=false;
  function finish(v:PracticeResult){if(done)return;done=true;clearTimeout(timer);window.removeEventListener('message',receive);signal.removeEventListener('abort',abort);frame.remove();resolve(v);}
  function abort(){finish(result('STOPPED','','Execution stopped.',started));}
  function receive(e:MessageEvent){
   if(e.source!==frame.contentWindow||e.origin!==origin||!e.data||typeof e.data!=='object')return;
   if(e.data.type==='rtc-java-ready'&&!ready){ready=true;frame.contentWindow?.postMessage({type:'rtc-java-run',nonce,source,input},origin);return;}
   if(e.data.type!=='rtc-java-result'||e.data.nonce!==nonce)return;
   const allowed=['COMPLETED','COMPILATION_ERROR','RUNTIME_ERROR','UNAVAILABLE','OUTPUT_LIMIT'];
   if(!allowed.includes(e.data.status)||typeof e.data.stdout!=='string'||typeof e.data.stderr!=='string')return;
   finish(result(e.data.status,e.data.stdout,e.data.stderr,started));
  }
  const timer=window.setTimeout(()=>finish(result('TIMEOUT','','Java runtime startup or execution exceeded 180 seconds. Verify the Java runner is deployed and allowed by the backend CORS origins.',started)),180000);
  window.addEventListener('message',receive);signal.addEventListener('abort',abort,{once:true});
  if(signal.aborted){abort();return;}
  frame.src=origin+'/browser-java/index.html#'+encodeURIComponent(location.origin);document.body.append(frame);
 });
}
