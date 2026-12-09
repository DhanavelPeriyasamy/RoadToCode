import Editor, { loader } from '@monaco-editor/react';
import * as monaco from 'monaco-editor';
import EditorWorker from 'monaco-editor/esm/vs/editor/editor.worker?worker';
import TypeScriptWorker from 'monaco-editor/esm/vs/language/typescript/ts.worker?worker';
(self as typeof self & {MonacoEnvironment: {getWorker: (id: string, label: string) => Worker}}).MonacoEnvironment={getWorker(_id:string,label:string){return label==='typescript'||label==='javascript'?new TypeScriptWorker():new EditorWorker();}};
loader.config({monaco});
export default function CodeEditor({language,value,onChange,theme}:{language:string;value:string;onChange:(v:string)=>void;theme:'dark'|'light'}){return <Editor height="390px" language={language} value={value} theme={theme==='dark'?'vs-dark':'light'} onChange={v=>onChange(v??'')} loading={<div className="empty">Loading editor…</div>} options={{minimap:{enabled:false},fontSize:14,fontFamily:'JetBrains Mono, Consolas, monospace',wordWrap:'on',automaticLayout:true,scrollBeyondLastLine:false,ariaLabel:'Source code editor',padding:{top:14}}}/>;}
