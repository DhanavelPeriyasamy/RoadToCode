import type { Profile } from '../types';
export interface Session {accessToken:string;refreshToken:string;profile:Profile}
const base=(import.meta.env.VITE_API_URL||'').replace(/\/$/,'');
let current:Session|null=null;
try{const raw=sessionStorage.getItem('rtc.session');if(raw)current=JSON.parse(raw) as Session;}catch{/* storage may be blocked */}
export function session(){return current;}
export function storeSession(next:Session|null){current=next;try{if(next)sessionStorage.setItem('rtc.session',JSON.stringify(next));else sessionStorage.removeItem('rtc.session');}catch{/* retain in memory */}}
async function request<T>(path:string,method:string,body:unknown,token?:string):Promise<T>{
 const headers:Record<string,string>={Accept:'application/json'};if(body!==undefined)headers['Content-Type']='application/json';if(token)headers.Authorization='Bearer '+token;
 let response:Response;
 try{response=await fetch(base+'/api'+path,{method,headers,body:body===undefined?undefined:JSON.stringify(body),signal:AbortSignal.timeout(60000),cache:'no-store'});}catch{throw new Error('Unable to connect to RoadToCode services. Please try again.');}
 if(!response.ok){let message='Request failed ('+response.status+').';try{const data=await response.json();if(typeof data.message==='string')message=data.message;}catch{/* non-JSON error */}throw new ApiError(response.status,message);}
 if(response.status===204)return undefined as T;
 if(!response.headers.get('content-type')?.includes('application/json'))throw new Error('RoadToCode API is not connected. Check the server address.');
 return await response.json() as T;
}
export class ApiError extends Error {constructor(public status:number,message:string){super(message);}}
let refreshing:Promise<Session>|null=null;
async function refresh(){if(!current)throw new ApiError(401,'Please sign in.');if(!refreshing){const old=current;refreshing=request<Session>('/auth/refresh','POST',{refreshToken:old.refreshToken}).then(next=>{if(current===old)storeSession(next);else throw new ApiError(401,'Session changed.');return next;}).catch(e=>{if(current===old&&e instanceof ApiError&&e.status===401)storeSession(null);throw e;}).finally(()=>{refreshing=null;});}return refreshing;}
export async function api<T>(path:string,method='GET',body?:unknown,auth=false):Promise<T>{
 if(!auth)return request<T>(path,method,body);
 const token=current?.accessToken;if(!token)throw new ApiError(401,'Please sign in.');
 try{return await request<T>(path,method,body,token);}catch(e){if(!(e instanceof ApiError)||e.status!==401)throw e;if(current?.accessToken!==token&&current)return request<T>(path,method,body,current.accessToken);const next=await refresh();return request<T>(path,method,body,next.accessToken);}
}
