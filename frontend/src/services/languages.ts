import type { Language,Problem } from '../types';
const java=(body:string)=>'import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n'+body+'\n        // Write your solution here.\n    }\n}\n';
const cpp=(body:string)=>'#include <iostream>\n#include <string>\n#include <vector>\nusing namespace std;\n\nint main() {\n'+body+'\n    // Write your solution here.\n    return 0;\n}\n';
export const codeTemplates:Record<Language,string>={java:java('        // Read the input using Scanner.'),python:'# Read the input using input().\n# Write your solution here.\n',cpp:cpp('    // Read the input using cin or getline.'),javascript:'// Read the input using readline().\n// Write your solution here.\n'};
export const languageNames:Record<Language,string>={java:'Java',python:'Python',cpp:'C++',javascript:'JavaScript'};
export const typedProblem=(p:Problem)=>p.description.includes('Read one JSON value from standard input.');
export const tupleProblem=(p:Problem)=>p.description.split('\n').some(line=>line.startsWith('Input: ['));
export function inputInstructions(p:Problem):string{
 if(!typedProblem(p))return '';
 if(tupleProblem(p))return 'Read the listed arguments in order, one scalar per line. For each array, first read its length, then its elements in order. Nested arrays also start with their own length.';
 const raw=p.examples[0]?.input.trim()??'';
 if(raw.startsWith('['))return 'Read the array length first, then its elements in order, one value per line. Nested arrays start with their own length. A missing tree node is represented by null.';
 if(raw.startsWith('"'))return 'Read the complete line as a string, including spaces. An empty line is an empty string.';
 return 'Read the value using its stated data type.';
}
export function visibleDescription(p:Problem):string{
 const description=p.description.replace('Read one JSON value from standard input. Print one compact JSON value to standard output (no prompts or extra text).','').trim();
 return typedProblem(p)?description+'\n\nInput format: '+inputInstructions(p)+'\nOutput format: Print only the result, without prompts. Print strings and booleans directly; lists may use bracket notation or space-separated numeric values.':description;
}
export function templateFor(language:Language,p:Problem):string{
 if(!typedProblem(p))return codeTemplates[language];
 const raw=p.examples[0]?.input.trim()??'';
 if(!tupleProblem(p)&&/^-?\d+$/.test(raw)){
  return {java:java('        long n = sc.nextLong();'),python:'n = int(input())\n\n# Write your solution here.\n',cpp:cpp('    long long n;\n    cin >> n;'),javascript:'const n = Number(readline());\n\n// Write your solution here.\n'}[language];
 }
 if(!tupleProblem(p)&&raw.startsWith('"')){
  return {java:java('        String s = sc.nextLine();'),python:'s = input()\n\n# Write your solution here.\n',cpp:cpp('    string s;\n    getline(cin, s);'),javascript:'const s = readline();\n\n// Write your solution here.\n'}[language];
 }
 if(!tupleProblem(p)&&raw.startsWith('[')&&!p.description.includes('Heap-index')&&!p.description.includes('matrix')&&!p.description.includes('pairs')&&!p.description.includes('strings')){
  return {java:java('        int n = sc.nextInt();\n        long[] a = new long[n];\n        for (int i = 0; i < n; i++) a[i] = sc.nextLong();'),python:'n = int(input())\na = [int(input()) for _ in range(n)]\n\n# Write your solution here.\n',cpp:cpp('    int n;\n    cin >> n;\n    vector<long long> a(n);\n    for (auto &x : a) cin >> x;'),javascript:'const n = Number(readline());\nconst a = Array.from({length: n}, () => Number(readline()));\n\n// Write your solution here.\n'}[language];
 }
 return codeTemplates[language];
}
