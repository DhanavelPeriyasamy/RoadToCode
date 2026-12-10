import type { PracticeReport } from '../services/practiceValidation';
const titles:Record<string,string>={CORRECT:'Correct answer',WRONG_ANSWER:'Wrong answer',COMPLETED:'Execution completed — no expected answer',COMPILATION_ERROR:'Compilation error',RUNTIME_ERROR:'Runtime error',TIMEOUT:'Time limit exceeded',STOPPED:'Stopped',UNAVAILABLE:'Runtime unavailable',OUTPUT_LIMIT:'Output limit exceeded'};
export function PracticeResults({report,running}:{report:PracticeReport;running:boolean}){
 const completed=report.cases.length;const allExpected=completed>0&&report.cases.every(c=>c.expected!==null);
 const allPassed=completed===report.total&&report.passed===report.total&&report.total>0;
 const wrong=report.cases.some(c=>c.verdict==='WRONG_ANSWER');
 const failed=report.cases.some(c=>!['CORRECT','WRONG_ANSWER','COMPLETED'].includes(c.verdict));
 const headline=running?'Checking test cases…':report.stopped?'Stopped':allPassed?'All public test cases passed':wrong?'Wrong answer':failed?'Execution failed':!allExpected?'Execution completed':'Validation incomplete';
 return <div className="practice-results" role="status" aria-live="polite">
  <div className="practice-summary"><strong className={allPassed&&!running?'practice-pass':!running&&(wrong||failed)?'practice-fail':''}>{headline}</strong><span>{completed}/{report.total} executed · {report.elapsedMs} ms elapsed</span></div>
  {allExpected&&<p className="practice-count">{report.passed}/{report.total} tests passed {report.total>completed?'('+ (report.total-completed)+' not run)':''}</p>}
  {report.cases.map((c,i)=><details key={i} className="practice-case" open={report.cases.length===1||c.verdict!=='CORRECT'}>
   <summary><strong>{c.label}</strong><span className={c.verdict==='CORRECT'?'practice-pass':c.verdict==='COMPLETED'?'muted':'practice-fail'}>{titles[c.verdict]??c.verdict}</span></summary>
   <div className="practice-case-body"><label>Input<pre>{c.input||'(empty)'}</pre></label><label>Your output<pre>{c.execution.stdout||'(no output)'}</pre></label>
   {c.expected!==null&&<label>Expected output<pre>{(c.displayExpected??c.expected)||'(empty)'}</pre></label>}
   {c.execution.stderr&&<label>Diagnostics<pre>{c.execution.stderr}</pre></label>}<small>{c.execution.elapsedMs} ms · includes runtime startup</small></div>
  </details>)}
 </div>;
}
