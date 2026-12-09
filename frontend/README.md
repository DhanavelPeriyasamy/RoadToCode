# RoadToCode frontend

React, TypeScript, Vite, Monaco Editor and the RoadToCode design system.

Install dependencies with npm install and start development with npm run dev. The Vite server forwards /api to localhost:8080. Run npm test and npm run build to validate the application.

The application uses Spring Boot APIs for accounts, bookmarks, submissions, contests, rankings, analytics, discussions and administration. Code drafts and theme preferences remain on the device. The public practice library remains readable when the service is unavailable. Submitted programs enter the persistent evaluation queue; actual verdicts require the independent judge worker.

For separately hosted frontend deployments, set VITE_API_URL to the backend HTTPS origin. Do not put secrets in VITE variables. Use the root Docker Compose stack for local full-stack development.
