import { Suspense,lazy,useState,useEffect,useRef } from 'react';
import { Link,useParams,useSearchParams,useNavigate } from 'react-router-dom';
import { ArrowLeft,Play,Send,RotateCcw,Bookmark,CheckCircle2 } from 'lucide-react';
import { useApp } from '../context/AppContext';
import { useLocalStorage } from '../hooks/useLocalStorage';
import { languageNames,templateFor,visibleDescription,typedProblem } from '../services/languages';
import { DifficultyBadge,Empty } from '../components/UI';
import { api } from '../services/api';
import { runBrowser } from '../services/browserRunner';
import { validateCases,type PracticeReport } from '../services/practiceValidation';
import { PracticeResults } from '../components/PracticeResults';
import type { Language,Problem } from '../types';
const CodeEditor=lazy(()=>import('../components/CodeEditor'));
function WorkspaceBody({problem:p,number}:{problem:Problem;number:number}){
 const {theme,bookmarks,toggleBookmark,submitCode,submissions,solvedSlugs,profile,online}=useApp();
 const navigate=useNavigate();const [params]=useSearchParams();const contest=params.get('contest')??undefined;
 const [leftTab,setLeftTab]=useState<'description'|'history'>('description');
 const [busy,setBusy]=useState(false);const [local,setLocal]=useState<PracticeReport|null>(null);
 const [passedKey,setPassedKey]=useState('');const abortRef=useRef<AbortController|null>(null);
 useEffect(()=>()=>abortRef.current?.abort(),[]);
 const [submissionId,setSubmissionId]=useState('');const latest=submissions.find(s=>s.id===submissionId);
 const [language,setLanguage]=useLocalStorage<Language>('rtc.lang','java');
 const [drafts,setDrafts]=useLocalStorage<Partial<Record<Language,string>>>('rtc.draft.'+p.slug,{});
 const code=drafts[language]??templateFor(language,p);
 const [example,setExample]=useState(0);const [result,setResult]=useState('');const [tab,setTab]=useState<'test'|'result'>('test');
 const typed=typedProblem(p);const dataReady=!typed||p.examples.every(ex=>ex.practiceInput!=null&&ex.practiceOutput!=null);
 const tests=p.examples.map((ex,i)=>({label:'Case '+(i+1),input:ex.practiceInput??ex.input,expected:ex.output,displayExpected:ex.practiceOutput??ex.output,natural:typed}));
 const key=JSON.stringify([language,code,tests]);
 const canSubmit=passedKey===key&&tests.length>0;
 const solved=solvedSlugs.includes(p.slug)||submissions.some(s=>s.slug===p.slug&&s.status==='ACCEPTED'&&s.mode==='SUBMIT');
 const change=(v:string)=>{setDrafts(d=>({...d,[language]:v}));setPassedKey('');};
 async function practice(){
  setBusy(true);setTab('result');setSubmissionId('');setLocal(null);setPassedKey('');setResult('Running test cases…');
  if(!dataReady){setResult('Input data is not updated. Refresh after the backend deployment.');setBusy(false);return;}
  const controller=new AbortController();abortRef.current=controller;
  try{const report=await validateCases(language,code,tests,controller.signal,runBrowser,setLocal);setLocal(report);setResult('');
   if(!report.stopped&&report.total>0&&report.passed===report.total&&report.cases.length===report.total)setPassedKey(key);
  }catch(e){setResult(e instanceof Error?e.message:'Execution failed.');}
  finally{abortRef.current=null;setBusy(false);}
 }
 async function send(){
  if(!canSubmit||busy)return;
  if(!profile){navigate('/login',{state:{from:'/problems/'+p.slug+(contest?'?contest='+contest:'')}});return;}
  setBusy(true);setTab('result');setLocal(null);setSubmissionId('');setResult('Submitting…');
  try{const status=await api<{workerRecentlySeen:boolean}>('/judge/status');if(!status.workerRecentlySeen){setResult('Submission service is unavailable. Your public tests passed; please try again later.');return;}
   const s=await submitCode(p.id,language,code,undefined,contest,typed?'TYPED':'JSON');setSubmissionId(s.id);setResult('Evaluating submission…');
  }catch(e){setResult(e instanceof Error?e.message:'Submission failed.');}
  finally{setBusy(false);}
 }
 const awaiting=latest?.status==='QUEUED'||latest?.status==='PROCESSING';
 const current=tests[example];
 return <>
  <div className="workspace-top"><Link className="inline-link" to="/problems"><ArrowLeft size={17}/> Problems</Link>{contest&&<span className="service-pill">Contest mode</span>}</div>
  <div className="workspace-grid">
   <section className="panel problem-pane">
    <div className="tabs"><button className={leftTab==='description'?'active':''} onClick={()=>setLeftTab('description')}>Description</button><button className={leftTab==='history'?'active':''} onClick={()=>setLeftTab('history')}>Submissions</button></div>
    {leftTab==='description'?<><div className="eyebrow">CHALLENGE {String(number).padStart(3,'0')}</div><h1>{p.title}</h1>
    <div className="actions"><DifficultyBadge value={p.difficulty}/>{solved&&<span className="practice-pass"><CheckCircle2 size={16}/> Solved</span>}<button className="icon-button" aria-label="Toggle bookmark" aria-pressed={bookmarks.includes(p.slug)} onClick={()=>toggleBookmark(p.slug)}><Bookmark size={19} fill={bookmarks.includes(p.slug)?'currentColor':'none'}/></button></div>
    <p style={{whiteSpace:'pre-line'}}>{visibleDescription(p)}</p><h3>Examples</h3>
    {tests.map((ex,i)=><div className="example" key={i}><strong>Example {i+1}</strong><span>Input</span><pre>{ex.input||'(empty)'}</pre><span>Expected output</span><pre>{ex.displayExpected||'(empty)'}</pre>{p.examples[i].explanation&&<small>{p.examples[i].explanation}</small>}</div>)}
    <h3>Constraints</h3><ul>{p.constraints.map(c=><li key={c}>{c}</li>)}</ul><div className="tags">{p.tags.map(t=><span key={t}>{t}</span>)}</div></>:<div className="stack"><h2>Submission history</h2>{!profile?<Link to="/login">Sign in to view your solutions</Link>:submissions.filter(s=>s.slug===p.slug&&s.mode==='SUBMIT').length?submissions.filter(s=>s.slug===p.slug&&s.mode==='SUBMIT').map(s=><Link key={s.id} className="challenge-row" to={'/submissions/'+s.id}><strong>{s.status.replaceAll('_',' ')}</strong><span>{languageNames[s.language]}</span></Link>):<Empty>No submissions for this problem.</Empty>}</div>}
   </section>
   <section className="panel editor-pane">
    <div className="editor-toolbar"><select aria-label="Programming language" value={language} onChange={e=>{setLanguage(e.target.value as Language);setPassedKey('');}} disabled={busy}>{Object.entries(languageNames).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select><button className="icon-button" aria-label="Reset source code" disabled={busy} onClick={()=>change(templateFor(language,p))}><RotateCcw size={18}/></button><span className="muted">Draft autosaved locally</span></div>
    <Suspense fallback={<div className="empty">Loading coding workspace…</div>}><CodeEditor language={language} value={code} onChange={change} theme={theme}/></Suspense>
    <div className="editor-actions">
     <button className="button secondary" disabled={busy||awaiting||!code.trim()||!tests.length} onClick={()=>void practice()}><Play size={16}/>{busy&&abortRef.current?'Running…':'Run'}</button>
     {busy&&abortRef.current&&<button className="button secondary" onClick={()=>abortRef.current?.abort()}>Stop</button>}
     <button className="button primary" disabled={busy||awaiting||!online||!canSubmit} onClick={()=>void send()}><Send size={16}/>{awaiting?'Evaluating…':'Submit'}</button>
    </div>
    <div className="test-pane"><div className="tabs"><button className={tab==='test'?'active':''} onClick={()=>setTab('test')}>Test cases ({tests.length})</button><button className={tab==='result'?'active':''} onClick={()=>setTab('result')}>Result</button></div>
     {tab==='test'?<><div className="actions">{tests.map((ex,i)=><button className={'button secondary small '+(example===i?'selected':'')} key={i} onClick={()=>setExample(i)}>{ex.label}</button>)}</div>{current&&<><label>Input<pre>{current.input||'(empty)'}</pre></label><label>Expected output<pre>{current.displayExpected||'(empty)'}</pre></label></>}</>:<div role="status" className="notice">
      {local?<PracticeResults report={local} running={busy}/>:latest?<><strong className={latest.status==='ACCEPTED'?'practice-pass':awaiting?'':'practice-fail'}>{latest.status==='ACCEPTED'?'Accepted':awaiting?'Evaluating submission…':latest.status.replaceAll('_',' ')}</strong>{latest.totalCount!=null&&<p>{latest.passedCount??0}/{latest.totalCount} test cases passed</p>}{latest.status==='ACCEPTED'&&<p>Problem solved</p>}{latest.runtimeMs!=null&&<p>Execution time: {latest.runtimeMs} ms</p>}<Link to={'/submissions/'+latest.id}>View submission</Link></>:result||'No results yet.'}
     </div>}
    </div>
   </section>
  </div>
 </>;
}
export default function Workspace(){const {slug}=useParams();const {problems,loading,online}=useApp();const p=problems.find(x=>x.slug===slug);return p?<WorkspaceBody key={p.slug} problem={p} number={problems.findIndex(x=>x.id===p.id)+1}/>:<Empty>{loading?'Loading problem…':!online?'Unable to load problem.':'Problem not found.'} <Link to="/problems">Return to library</Link></Empty>;}
