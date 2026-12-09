# RoadToCode frontend

The RoadToCode web application is built with React, TypeScript and Vite. It includes responsive dark and light themes, a custom road-and-code logo, a Monaco coding workspace, searchable practice library, bookmarks, submission history, timed practice contests, rankings, analytics, profiles, discussions, settings and problem management.

## Local development

Node.js 22 recommended.

```bash
npm install
npm run dev
```

Open http://localhost:5173. Run `npm test` for utility tests and `npm run build` for the production bundle.

## Design system

Background #0B1120, surface #111827, indigo #6366F1, green #22C55E and rose #F43F5E. Inter and JetBrains Mono use system fallbacks.

## Service integration

User activity and practice registrations are stored on the device. Account authentication, protected administrator access, evaluation and server-backed rankings require backend integration. Submissions saved locally remain unevaluated, and rankings are empty until verified data is available. Do not enter credentials or sensitive information.

## Docker

```bash
docker build -t roadtocode-ui .
docker run --rm -p 5173:5173 roadtocode-ui
```

Nginx serves the compiled application and supports React Router history navigation.
