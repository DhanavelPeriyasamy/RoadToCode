export type Difficulty = 'Easy' | 'Medium' | 'Hard';
export type Language = 'java' | 'python' | 'cpp' | 'javascript';
export interface Example { input: string; output: string; explanation?: string }
export interface Problem { id: number; slug: string; title: string; difficulty: Difficulty; tags: string[]; description: string; constraints: string[]; examples: Example[]; acceptance: number }
export interface Submission { id: string; problem: string; slug: string; language: Language; status: 'Not evaluated' | 'Accepted (sample)' | 'Wrong answer (sample)'; createdAt: string; code: string }
export interface Contest { id: string; name: string; description: string; startsAt: string; duration: number; problems: string[] }
export interface Profile { username: string; bio: string }
export interface Discussion { id: string; author: string; title: string; body: string; createdAt: string }
