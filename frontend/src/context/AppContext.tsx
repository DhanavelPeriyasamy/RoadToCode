import { createContext,useContext,useEffect,useState,useCallback,useRef,type ReactNode } from 'react';
import { useLocalStorage } from '../hooks/useLocalStorage';
import { api,session,storeSession,ApiError,type Session } from '../services/api';
import type {Profile,Problem,Submission,Discussion,Contest,Rank,Analytics,Language} from '../types';
const emptyAnalytics:Analytics={submissions:0,attempted:0,solved:0,accepted:0,evaluated:0};
function useAppState(){
 const [profile,setProfile]=useState<Profile|null>(null);
 const [authLoading,setAuthLoading]=useState(!!session());
 const [theme,setTheme]=useLocalStorage<'dark'|'light'>('rtc.theme','dark');
 const [problems,setProblems]=useState<Problem[]>([]);
 const [submissions,setSubmissions]=useState<Submission[]>([]);
 const [solvedSlugs,setSolvedSlugs]=useState<string[]>([]);
 const [bookmarks,setBookmarks]=useState<string[]>([]);
 const [registered,setRegistered]=useState<string[]>([]);
 const [contests,setContests]=useState<Contest[]>([]);
 const [discussions,setDiscussions]=useState<Discussion[]>([]);
 const [rankings,setRankings]=useState<Rank[]>([]);
 const [analytics,setAnalytics]=useState<Analytics>(emptyAnalytics);
 const [online,setOnline]=useState(false);
 const [loading,setLoading]=useState(true);
 const [error,setError]=useState('');
 const publicBusy=useRef(false);
 const privateBusy=useRef(false);
 const generation=useRef(0);
 const fail=(e:unknown)=>{setError(e instanceof Error?e.message:'Request failed.');if(!session())setProfile(null);};
 const loadPublic=useCallback(async()=>{if(publicBusy.current)return;publicBusy.current=true;setLoading(true);try{
   const p=await api<Problem[]>('/problems');setProblems(p);setOnline(true);setError('');
   const [c,d,r]=await Promise.allSettled([api<Contest[]>('/contests'),api<Discussion[]>('/discussions'),api<Rank[]>('/leaderboard')]);
   if(c.status==='fulfilled')setContests(c.value);if(d.status==='fulfilled')setDiscussions(d.value);if(r.status==='fulfilled')setRankings(r.value);
   if([c,d,r].some(x=>x.status==='rejected'))setError('Some services could not be loaded. Please refresh.');
 }catch(e){setOnline(false);setError(e instanceof Error?e.message:'Service unavailable.');}finally{publicBusy.current=false;setLoading(false);}},[]);
 const loadPrivate=useCallback(async()=>{if(!session()||privateBusy.current)return;privateBusy.current=true;const version=generation.current;
  try{const p=await api<Profile>('/auth/me','GET',undefined,true);if(generation.current!==version)return;setProfile(p);
   const [s,b,c,a,solved]=await Promise.all([api<Submission[]>('/submissions/me','GET',undefined,true),api<string[]>('/bookmarks','GET',undefined,true),api<string[]>('/registrations','GET',undefined,true),api<Analytics>('/analytics/me','GET',undefined,true),api<string[]>('/solved','GET',undefined,true)]);
   if(generation.current!==version)return;setSubmissions(s);setBookmarks(b);setRegistered(c);setAnalytics(a);setSolvedSlugs(solved);
  }catch(e){if(generation.current===version){if(!session()||(e instanceof ApiError&&e.status===401)){storeSession(null);setProfile(null);setSubmissions([]);setSolvedSlugs([]);setBookmarks([]);setRegistered([]);setAnalytics(emptyAnalytics);}setError(e instanceof Error?e.message:'Unable to load account.');}}
  finally{privateBusy.current=false;if(generation.current===version)setAuthLoading(false);}
 },[]);
 useEffect(()=>{document.documentElement.dataset.theme=theme;},[theme]);
 useEffect(()=>{void loadPublic();void loadPrivate();},[loadPublic,loadPrivate]);
 useEffect(()=>{const id=window.setInterval(()=>{if(session())void loadPrivate();},10000);return()=>window.clearInterval(id);},[loadPrivate]);
 async function authenticate(email:string,password:string,username?:string){const next=await api<Session>(username?'/auth/register':'/auth/login','POST',username?{email,password,username}:{email,password});generation.current++;storeSession(next);setProfile(next.profile);setAuthLoading(false);setSubmissions([]);setSolvedSlugs([]);setBookmarks([]);setRegistered([]);setAnalytics(emptyAnalytics);setError('');void loadPublic();void loadPrivate();}
 async function signOut(){const old=session();generation.current++;storeSession(null);setProfile(null);setAuthLoading(false);setSubmissions([]);setSolvedSlugs([]);setBookmarks([]);setRegistered([]);setAnalytics(emptyAnalytics);if(old)try{await api('/auth/logout','POST',{refreshToken:old.refreshToken});}catch{/* session cleared locally */}}
 async function updateBio(bio:string){const p=await api<Profile>('/auth/me','PUT',{bio},true);setProfile(p);}
 async function toggleBookmark(slug:string){try{await api('/bookmarks/'+encodeURIComponent(slug),bookmarks.includes(slug)?'DELETE':'PUT',undefined,true);setBookmarks(await api<string[]>('/bookmarks','GET',undefined,true));}catch(e){fail(e);}}
 async function toggleContest(id:string){try{await api('/contests/'+id+'/register',registered.includes(id)?'DELETE':'POST',undefined,true);setRegistered(await api<string[]>('/registrations','GET',undefined,true));}catch(e){fail(e);}}
 async function submitCode(problemId:number,language:Language,sourceCode:string,input?:string,contest?:string,inputFormat:'JSON'|'TYPED'='JSON'){const path=input!==undefined?'/code/run':contest?'/contests/'+encodeURIComponent(contest)+'/submit':'/submissions';const item=await api<Submission>(path,'POST',{problemId,language,sourceCode,inputFormat,...(input===undefined?{}:{input})},true);setSubmissions(v=>[item,...v.filter(s=>s.id!==item.id)]);void loadPrivate();return item;}
 async function addProblem(p:unknown){await api('/admin/problems','POST',p,true);await loadPublic();}
 async function publish(title:string,body:string){setDiscussions(await api<Discussion[]>('/discussions','POST',{title,body},true));}
 return {profile,authLoading,theme,setTheme,problems,submissions,solvedSlugs,bookmarks,contests,registered,discussions,rankings,analytics,online,loading,error,clearError:()=>setError(''),authenticate,signOut,updateBio,toggleBookmark,toggleContest,submitCode,addProblem,publish,loadPublic,loadPrivate};
}
const AppContext=createContext<ReturnType<typeof useAppState>|null>(null);
export function AppProvider({children}:{children:ReactNode}){const value=useAppState();return <AppContext.Provider value={value}>{children}</AppContext.Provider>;}
export function useApp(){const value=useContext(AppContext);if(!value)throw new Error('Missing AppProvider');return value;}
