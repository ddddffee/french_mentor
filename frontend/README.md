# Frontend

React + TypeScript + Vite frontend for FrenchMentor AI.

## Phase 0 Scope

Implemented in Phase 0:

1. Vite project skeleton.
2. React Router.
3. TanStack Query.
4. API client.
5. Health check page.
6. Docker image with self-contained Vite build and Java static file server for SPA serving plus `/api` proxy.

## Phase 1 Scope

Implemented in Phase 1:

1. `/login` page.
2. `/register` page.
3. Protected home route at `/`.
4. Zustand auth store with local session restore.
5. Axios bearer token interceptor and automatic session clearing on `401`.
6. Header login state and logout action.

## Phase 2 Scope

Implemented in Phase 2:

1. `/courses` course list page.
2. `/courses/:courseId` course detail page with chapters.
3. `/chapters/:chapterId` chapter detail page with knowledge points.
4. Home page entry into the course browser.
5. Loading, empty, error, and success states for course browsing.

## Run

```bash
npm install
npm run dev
```

The app proxies `/api` requests to `http://localhost:8080` during local development.

Docker Compose serves the built frontend on `http://localhost:5173` and proxies `/api` requests to the backend service.
