import type { ReactNode } from 'react';
import type { Difficulty } from '../types';
export function DifficultyBadge({value}:{value:Difficulty}){return <span className={'difficulty '+value.toLowerCase()}>{value}</span>;}
export function PageHeader({eyebrow,title,description,action}:{eyebrow?:string;title:string;description?:string;action?:ReactNode}){return <header className="page-header"><div>{eyebrow&&<div className="eyebrow">{eyebrow}</div>}<h1>{title}</h1>{description&&<p>{description}</p>}</div>{action}</header>;}
export function Stat({label,value,detail,icon}:{label:string;value:ReactNode;detail?:string;icon?:ReactNode}){return <article className="panel stat"><div className="stat-top"><span>{label}</span>{icon}</div><strong>{value}</strong>{detail&&<small>{detail}</small>}</article>;}
export function Empty({children}:{children:ReactNode}){return <div className="empty">{children}</div>;}
export function DemoNote(){return <div className="notice" role="note"><strong>Frontend preview.</strong> Data is stored locally in this browser. Authentication, judging and server-side rankings are not connected.</div>;}
