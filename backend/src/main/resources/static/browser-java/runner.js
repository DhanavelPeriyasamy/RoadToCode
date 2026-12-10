(() => {
 "use strict";
 let parentOrigin;try{parentOrigin=decodeURIComponent(location.hash.slice(1));if(new URL(parentOrigin).origin!==parentOrigin||!/^https?:\/\//.test(parentOrigin))return;}catch{return;}
 let started=false;
 const send=(origin,nonce,status,stdout="",stderr="")=>parent.postMessage({type:"rtc-java-result",nonce,status,stdout:stdout.slice(0,65536),stderr:stderr.slice(0,65536)},origin);
 const decode=s=>new TextDecoder().decode(Uint8Array.from(atob(s),c=>c.charCodeAt(0)));
 function load(){return new Promise((resolve,reject)=>{
   const script=document.createElement("script");script.src="https://cjrtnc.leaningtech.com/5.0/loader.js";script.crossOrigin="anonymous";script.onload=resolve;script.onerror=()=>reject(new Error("Java runtime download failed"));document.head.append(script);
 });}
 addEventListener("message",async event=>{
  if(started||event.source!==parent||event.origin!==parentOrigin)return;
  const d=event.data;if(!d||d.type!=="rtc-java-run"||typeof d.nonce!=="string"||typeof d.source!=="string"||typeof d.input!=="string")return;
  if(new TextEncoder().encode(d.source).length>65536||new TextEncoder().encode(d.input).length>65536)return;
  started=true;
  try{
   console.info("RoadToCode Java: loading runtime");await load();
   await cheerpjInit({version:21,status:"none"});
   console.info("RoadToCode Java: runtime initialized");
   const lib=await cheerpjRunLibrary("/app/browser-java/bridge.jar");
   console.info("RoadToCode Java: library loaded");
   const Bridge=await lib.com.codearena.browser.BrowserJavaBridge;
   const output=String(await Bridge.run(d.source,d.input));
   const [status,stdout="",stderr=""]=output.split("\n");
   send(event.origin,d.nonce,status,decode(stdout),decode(stderr));
  }catch(error){send(event.origin,d.nonce,"UNAVAILABLE","",String(error?.message||error));}
 });
 parent.postMessage({type:"rtc-java-ready"},parentOrigin);
})();
