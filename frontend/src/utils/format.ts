import type { Difficulty, Problem } from '../types';
export function filterProblems(items: Problem[], query: string, difficulty: Difficulty | 'All', tag: string) {
 const q = query.trim().toLowerCase();
 return items.filter(p => (difficulty === 'All' || p.difficulty === difficulty) && (tag === 'All' || p.tags.includes(tag)) && (!q || [p.title,p.slug,...p.tags].some(x=>x.toLowerCase().includes(q))));
}
export function formatDate(value: string) { return new Intl.DateTimeFormat(undefined,{dateStyle:'medium',timeStyle:'short'}).format(new Date(value)); }
export function contestStatus(start:string,duration:number,now=Date.now()) { const t=Date.parse(start); return now<t?'Upcoming':now<t+duration*60000?'Live':'Ended'; }
export function countdown(target:number,now=Date.now()) { const seconds=Math.max(0,Math.floor((target-now)/1000)); return [Math.floor(seconds/3600),Math.floor(seconds%3600/60),seconds%60].map(x=>String(x).padStart(2,'0')).join(':'); }
