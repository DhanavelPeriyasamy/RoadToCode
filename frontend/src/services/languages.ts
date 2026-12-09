import type { Language } from '../types';
export const codeTemplates: Record<Language,string> = {
  "java": "import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Read JSON from standard input and print one JSON value.\n        // Write your solution here.\n    }\n}\n",
  "python": "import json, sys\n\n# Read a JSON value: data = json.load(sys.stdin)\n# Print one JSON value: print(json.dumps(result))\n# Write your solution here.\n",
  "cpp": "#include <iostream>\n#include <string>\nusing namespace std;\n\nint main() {\n    // Read JSON from standard input and print one JSON value.\n    // Write your solution here.\n    return 0;\n}\n",
  "javascript": "const fs = require('fs');\nconst input = fs.readFileSync(0, 'utf8');\n// Parse JSON with care for large integers; output one JSON value.\n// Write your solution here.\n"
};
export const languageNames: Record<Language,string> = {java:'Java 21',python:'Python 3.12',cpp:'C++20',javascript:'JavaScript (Node 22)'};
