import { createContext,useContext,useEffect,useState,useCallback,type ReactNode } from 'react';
import { useLocalStorage } from '../hooks/useLocalStorage';
import { problems as offlineProblems } from '../services/practiceData';
import { api,session,storeSession,type Session } from '../services/api';
import type {Profile,Problem,Submission,Discussion,Contest,Rank,Analytics,Language} from '../types';
const emptyAnalytics:Analytics={submissions:0,attempted:0,solved:0,accepted:0,evaluated:0};
function useAppState(){
 const [profile,setProfile]=useState<Profile|null>(session()?.profile??null);
 const [theme,setTheme]=useLocalStorage<'dark'|'light'>('rtc.theme','dark');
 const [problems,setProblems]=useState<Problem[]>(offlineProblems);
 const [submissions,setSubmissions]=useState<Submission[]>([]);
 const [bookmarks,setBookmarks]=useState<string[]>([]);
 const [registered,setRegistered]=useState<string[]>([]);
 const [contests,setContests]=useState<Contest[]>([]);
 const [discussions,setDiscussions]=useState<Discussion[]>([]);
 const [rankings,setRankings]=useState<Rank[]>([]);
 const [analytics,setAnalytics]=useState<Analytics>(emptyAnalytics);
 const [online,setOnline]=useState(false);
 const [error,setError]=useState('');
 const fail=(e:unknown)=>{setError(e instanceof Error?e.message:'Request failed.');if(!session())setProfile(null);};
 const loadPublic=useCallback(async()=>{try{const [p,c,d,r]=await Promise.all([api<Problem[]>('/problems'),api<Contest[]>('/contests'),api<Discussion[]>('/discussions'),api<Rank[]>('/leaderboard')]);setProblems(p);setContests(c);setDiscussions(d);setRankings(r);setOnline(true);}catch(e){setOnline(false);setError(e instanceof Error?e.message:'Service unavailable.');}},[]);
 const loadPrivate=useCallback(async()=>{if(!session())return;const owner=session()?.profile.username;try{const [p,s,b,c,a]=await Promise.all([api<Profile>('/auth/me','GET',undefined,true),api<Submission[]>('/submissions/me','GET',undefined,true),api<string[]>('/bookmarks','GET',undefined,true),api<string[]>('/registrations','GET',undefined,true),api<Analytics>('/analytics/me','GET',undefined,true)]);if(session()?.profile.username!==owner)return;setProfile(p);setSubmissions(s);setBookmarks(b);setRegistered(c);setAnalytics(a);}catch(e){if(!session())setProfile(null);setError(e instanceof Error?e.message:'Unable to load account.');}},[]);
 useEffect(()=>{document.documentElement.dataset.theme=theme;},[theme]);
 useEffect(()=>{void loadPublic();void loadPrivate();},[loadPublic,loadPrivate]);
 useEffect(()=>{if(!profile)return;const id=window.setInterval(()=>{void loadPrivate();},10000);return()=>window.clearInterval(id);},[profile?.username,loadPrivate]);
 async function authenticate(email:string,password:string,username?:string){const next=await api<Session>(username?'/auth/register':'/auth/login','POST',username?{email,password,username}:{email,password});storeSession(next);setProfile(next.profile);setError('');await loadPrivate();}
 async function signOut(){const old=session();storeSession(null);setProfile(null);setSubmissions([]);setBookmarks([]);setRegistered([]);setAnalytics(emptyAnalytics);if(old)try{await api('/auth/logout','POST',{refreshToken:old.refreshToken});}catch{/* session already cleared locally */}}
 async function updateBio(bio:string){const p=await api<Profile>('/auth/me','PUT',{bio},true);setProfile(p);}
 async function toggleBookmark(slug:string){try{await api('/bookmarks/'+encodeURIComponent(slug),bookmarks.includes(slug)?'DELETE':'PUT',undefined,true);setBookmarks(await api<string[]>('/bookmarks','GET',undefined,true));}catch(e){fail(e);}}
 async function toggleContest(id:string){try{await api('/contests/'+id+'/register',registered.includes(id)?'DELETE':'POST',undefined,true);setRegistered(await api<string[]>('/registrations','GET',undefined,true));}catch(e){fail(e);}}
 async function submitCode(problemId:number,language:Language,sourceCode:string,input?:string,contest?:string){const path=input!==undefined?'/code/run':contest?'/contests/'+encodeURIComponent(contest)+'/submit':'/submissions';const item=await api<Submission>(path,'POST',{problemId,language,sourceCode,...(input===undefined?{}:{input})},true);setSubmissions(v=>[item,...v.filter(s=>s.id!==item.id)]);void loadPrivate();return item;}
 async function addProblem(p:unknown){await api('/admin/problems','POST',p,true);await loadPublic();}
 async function publish(title:string,body:string){setDiscussions(await api<Discussion[]>('/discussions','POST',{title,body},true));}
 return {profile,theme,setTheme,problems,submissions,bookmarks,contests,registered,discussions,rankings,analytics,online,error,clearError:()=>setError(''),authenticate,signOut,updateBio,toggleBookmark,toggleContest,submitCode,addProblem,publish,loadPublic,loadPrivate};
}
const AppContext=createContext<ReturnType<typeof useAppState>|null>(null);
export function AppProvider({children}:{children:ReactNode}){const value=useAppState();return <AppContext.Provider value={value}>{children}</AppContext.Provider>;}
export function useApp(){const value=useContext(AppContext);if(!value)throw new Error('Missing AppProvider');return value;}
