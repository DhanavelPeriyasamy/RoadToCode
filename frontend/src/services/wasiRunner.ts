// Runtime command arguments adapted from Runno (MIT), Ben Taylor, https://github.com/taybenlor/runno.
import { WASIWorkerHost,type WASIFS } from '@runno/wasi';
import { fetchWASIFS } from '@runno/runtime';
import type { PracticeResult } from './browserRunner';
const assets='https://runno.dev/langs/';
const max=65536;
export async function runWasi(language:'python'|'javascript'|'cpp',source:string,input:string,signal:AbortSignal,started:number):Promise<PracticeResult>{
 let stdout='',stderr='',status:PracticeResult['status']='COMPLETED',host:WASIWorkerHost|undefined;
 let timer:number|undefined;let objectUrl:string|undefined;let stopped=false;
 const kill=()=>{stopped=true;try{host?.kill();}catch{/* no active worker */}};
 const abort=()=>{status='STOPPED';kill();};
 signal.addEventListener('abort',abort,{once:true});
 if(signal.aborted){signal.removeEventListener('abort',abort);return {status:'STOPPED',stdout:'',stderr:'',elapsedMs:0};}
 // Includes download and compilation; execution gets an independent shorter deadline.
 timer=window.setTimeout(()=>{status='TIMEOUT';kill();},180000);
 const stamp={access:new Date(),modification:new Date(),change:new Date()};
 if(language==='javascript'){
  // A small stdin compatibility layer for algorithm exercises, not the Node.js filesystem API.
  source="(()=>{const input="+JSON.stringify(input)+";let lines=input===\"\"?[]:input.replace(/\\r\\n/g,\"\\n\").split(\"\\n\");if(input.endsWith(\"\\n\"))lines.pop();let index=0;globalThis.readline=()=>index<lines.length?lines[index++]:null;globalThis.prompt=globalThis.readline;globalThis.require=(name)=>{if(name!==\"fs\"&&name!==\"node:fs\")throw new Error(\"Only stdin fs.readFileSync is supported\");return {readFileSync:(fd)=>{if(fd!==0&&fd!==\"/dev/stdin\")throw new Error(\"Only stdin is supported\");return input;}}};})();\n"+source;
 }
 let fs:WASIFS={'/program':{path:'/program',content:source,mode:'string',timestamps:stamp}};
 const check=()=>{if(stopped)throw new Error('Execution stopped');};
 const capture=(channel:'stdout'|'stderr',text:string)=>{
  if(channel==='stdout')stdout=(stdout+text).slice(0,max+1);else stderr=(stderr+text).slice(0,max+1);
  if(stdout.length>max||stderr.length>max){status='OUTPUT_LIMIT';kill();}
 };
 async function execute(url:string,args:string[],stdin:string,timeout:number){
  check();host=new WASIWorkerHost(url,{args,env:{},fs,stdout:t=>capture('stdout',t),stderr:t=>capture('stderr',t)});
  const current=host;const deadline=window.setTimeout(()=>{status='TIMEOUT';kill();},timeout);
  let finished=false;
  const work=current.start();
  // Write the WASI stdin buffer in small chunks. EOF is always signalled, including empty input.
  const buffer=new Uint8Array(current.stdinBuffer,4),view=new DataView(current.stdinBuffer);
  const bytes=new TextEncoder().encode(stdin);let offset=0;
  const feed=async()=>{
   while(!finished&&!stopped){
    if(view.getInt32(0)!==0){await new Promise(r=>setTimeout(r,5));continue;}
    if(offset===bytes.length){view.setInt32(0,-1);Atomics.notify(new Int32Array(current.stdinBuffer),0);return;}
    const n=Math.min(buffer.length,bytes.length-offset);buffer.set(bytes.subarray(offset,offset+n));offset+=n;view.setInt32(0,n);Atomics.notify(new Int32Array(current.stdinBuffer),0);
   }
  };
  void feed();
  try{const r=await work;fs=r.fs;return r.exitCode;}finally{finished=true;clearTimeout(deadline);try{current.kill();}catch{}host=undefined;}
 }
 try{
  if(language==='python'){
   fs={...fs,...await fetchWASIFS(assets+'python-3.11.3.tar.gz')};check();
   if(await execute(assets+'python-3.11.3.wasm',['python','/program'],input,30000)!==0)status='RUNTIME_ERROR';
  }else if(language==='javascript'){
   if(await execute(assets+'wasmedge_quickjs.wasm',['quickjs','/program'],'',15000)!==0)status='RUNTIME_ERROR';
  }else{
   fs={...fs,...await fetchWASIFS(assets+'clang-fs.tar.gz')};check();
   const compile=['clang','-cc1','-emit-obj','-disable-free','-isysroot','/sys','-internal-isystem','/sys/include/c++/v1','-internal-isystem','/sys/include','-internal-isystem','/sys/lib/clang/8.0.1/include','-ferror-limit','4','-O2','-o','/program.o','-std=c++17','-x','c++','/program'];
   if(await execute(assets+'clang.wasm',compile,'',90000)!==0)status='COMPILATION_ERROR';
   else if(await execute(assets+'wasm-ld.wasm',['wasm-ld','--no-threads','--export-dynamic','-z','stack-size=1048576','-L/sys/lib/wasm32-wasi','/sys/lib/wasm32-wasi/crt1.o','/program.o','-lc','-lc++','-lc++abi','-o','/program.wasm'],'',60000)!==0)status='COMPILATION_ERROR';
   else{
    const binary=fs['/program.wasm'];if(!binary||binary.mode!=='binary')throw new Error('Compiler did not produce a binary.');
    objectUrl=URL.createObjectURL(new Blob([new Uint8Array(binary.content)],{type:'application/wasm'}));stdout='';stderr='';
    if(await execute(objectUrl,['program'],input,15000)!==0)status='RUNTIME_ERROR';
   }
  }
 }catch(e){if(!stopped){status='UNAVAILABLE';stderr+=(e instanceof Error?e.message:'Runtime or compiler failed.');}}
 finally{clearTimeout(timer);signal.removeEventListener('abort',abort);if(objectUrl)URL.revokeObjectURL(objectUrl);}
 return {status,stdout:stdout.slice(0,max),stderr:stderr.slice(0,max),elapsedMs:Math.round(performance.now()-started)};
}
