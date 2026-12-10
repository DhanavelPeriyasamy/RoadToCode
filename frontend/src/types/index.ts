export type Difficulty = 'Easy' | 'Medium' | 'Hard';
export type Language = 'java' | 'python' | 'cpp' | 'javascript';
export interface Example { input: string; output: string; explanation?: string; practiceInput?: string|null; practiceOutput?: string|null }
export interface Problem { id: number; slug: string; title: string; difficulty: Difficulty; tags: string[]; description: string; constraints: string[]; examples: Example[] }
export interface Submission { id:string; problem:string; slug:string; language:Language; status:string; createdAt:string; code:string; mode:'RUN'|'SUBMIT'; runtimeMs:number|null; memoryKb:number|null; passedCount:number|null; totalCount:number|null; output:string|null }
export interface Contest { id: string; name: string; description: string; startsAt: string; duration: number; problems: string[] }
export interface Profile { username: string; bio: string; role:'USER'|'ADMIN' }
export interface Discussion { id: string; author: string; title: string; body: string; createdAt: string }
export interface Rank { name:string; solved:number; score:number; penalty:number }
export interface Analytics { submissions:number; attempted:number; solved:number; accepted:number; evaluated:number }
