# RoadToCode frontend

React, TypeScript, Vite, Monaco Editor and the RoadToCode design system.

Install dependencies with npm install and start development with npm run dev. The Vite server forwards /api to localhost:8080. Run npm test and npm run build to validate the application.

The application uses Spring Boot APIs for accounts, bookmarks, submissions, contests, rankings, analytics, discussions and administration. Code drafts and theme preferences remain on the device. Run executes all public cases in the browser; Submit is enabled only when the current solution passes every public case. Submit sends the source to the independent judge for public and private evaluation. The library marks a problem solved only after the server returns an accepted verdict. Java uses CheerpJ; Python, C++ and JavaScript use WebAssembly runtimes. See [browser execution](../docs/BROWSER_EXECUTION.md).

For separately hosted frontend deployments, set VITE_API_URL to the backend HTTPS origin. Do not put secrets in VITE variables. Use the root Docker Compose stack for local full-stack development.
