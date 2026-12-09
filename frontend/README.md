# RoadToCode frontend

React + TypeScript + Vite frontend with a responsive dark/light UI, original SVG logo (a road between code brackets), locally bundled Monaco Editor, problem filters, bookmarks, local submission history, contests, sample leaderboard, local analytics, demo identities, discussions, settings and an unprotected local admin preview.

## Run locally

Node.js 22 recommended.

    npm install
    npm run dev

Open http://localhost:5173. To build: npm run build. To run utility tests: npm test.

## Design

Dark background #0B1120, surface #111827, indigo #6366F1, green #22C55E and rose #F43F5E. Light theme is also available. Inter and JetBrains Mono have system fallbacks.

## Data and security

All demo state lives in browser localStorage. There is no real authentication, backend API integration, live ranking or judge execution. Run preview does not execute code; Save submission records a Not evaluated entry. Sample history and leaderboard data are labeled. Never enter secrets or real credentials. The admin screen is explicitly an unprotected local demo.

## Docker

Build with docker build -t roadtocode-ui . and run docker run --rm -p 5173:5173 roadtocode-ui. Nginx serves the compiled application with a history fallback for React Router.
