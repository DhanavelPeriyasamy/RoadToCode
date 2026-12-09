import { createContext, useContext, useEffect, type ReactNode } from 'react';
import { useLocalStorage } from '../hooks/useLocalStorage';
import { problems as seedProblems, contests as seedContests } from '../services/practiceData';
import type { Profile, Problem, Submission, Discussion, Contest } from '../types';
function useAppState(){
 const [profile,setProfile]=useLocalStorage<Profile|null>('rtc.profile',null);
 const [theme,setTheme]=useLocalStorage<'dark'|'light'>('rtc.theme','dark');
 const [problems,setProblems]=useLocalStorage<Problem[]>('rtc.problems.v1',seedProblems);
 const [submissions,setSubmissions]=useLocalStorage<Submission[]>('rtc.submissions.v1',[]);
 const [bookmarks,setBookmarks]=useLocalStorage<string[]>('rtc.bookmarks',[]);
 const [registered,setRegistered]=useLocalStorage<string[]>('rtc.contests',[]);
 const [contests,setContests]=useLocalStorage<Contest[]>('rtc.contestSchedule.v1',seedContests);
 const [discussions,setDiscussions]=useLocalStorage<Discussion[]>('rtc.discussions',[]);
 useEffect(()=>{document.documentElement.dataset.theme=theme;},[theme]);
 useEffect(()=>{setSubmissions(v=>v.filter(s=>s.status==='Not evaluated'));setDiscussions(v=>v.filter(d=>d.id!=='d1'));setContests(v=>v.map(c=>c.id==='practice'?{...c,description:'A timed practice challenge featuring mathematics, intervals and graphs.'}:c.id==='sprint'?{...c,name:'Weekly Practice Sprint'}:c.id==='algo'?{...c,name:'Algorithm Highway Practice'}:c));},[]);
 return {profile,setProfile,theme,setTheme,problems,setProblems,submissions,setSubmissions,bookmarks,contests,registered,discussions,setDiscussions,toggleBookmark:(slug:string)=>setBookmarks(v=>v.includes(slug)?v.filter(x=>x!==slug):[...v,slug]),toggleContest:(id:string)=>setRegistered(v=>v.includes(id)?v.filter(x=>x!==id):[...v,id])};
}
const AppContext=createContext<ReturnType<typeof useAppState>|null>(null);
export function AppProvider({children}:{children:ReactNode}) {const value=useAppState();return <AppContext.Provider value={value}>{children}</AppContext.Provider>;}
export function useApp(){const value=useContext(AppContext);if(!value)throw new Error('Missing AppProvider');return value;}
