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

## Phase 3 Scope

Implemented in Phase 3:

1. `/admin/documents` page.
2. Course and chapter selection for uploads.
3. Markdown, TXT, and PDF file upload.
4. Document status and chunk count display.
5. Reprocess and delete actions.
6. Loading, empty, error, and success states for document management.

## Phase 4 Scope

Implemented in Phase 4:

1. `/admin/documents` displays embedded chunk count.
2. Completed documents can trigger the backend Embed action.
3. Document list refreshes after embedding completes.

## Phase 5 Scope

Implemented in Phase 5:

1. `/tutor?courseId=&chapterId=` AI Tutor page.
2. Automatic conversation creation for selected course/chapter context.
3. Message list, user input, loading/error states, and retry.
4. Source citations and no-evidence indicators.
5. Chapter detail page entry into AI Tutor.

## Phase 6 Scope

Implemented in Phase 6:

1. `/scenarios?courseId=&chapterId=` scenario selection page.
2. `/practice/:sessionId` Agent Practice page.
3. Current state badge, message list, evaluation feedback, send action, and finish action.
4. Chapter detail page entry into Agent Practice.

## Phase 7 Scope

Implemented in Phase 7:

1. `/practice/:sessionId/result` practice result page.
2. `/learning-records` learning history page.
3. `/learning-records/:id` learning detail page with mistakes.
4. Header entry for learning records.

## Run

```bash
npm install
npm run dev
```

The app proxies `/api` requests to `http://localhost:8080` during local development.

Docker Compose serves the built frontend on `http://localhost:5173` and proxies `/api` requests to the backend service.

## Phase 8 Scope

Implemented in Phase 8:

1. Full learner flow entries from Home and header navigation.
2. `/tutor` course picker when no `courseId` is provided.
3. `/scenarios` course picker when no `courseId` is provided.
4. Route-level application error fallback.
5. Not-found page for unknown routes.
6. Responsive flow cards matching the existing panel/card UI.

Verified:

1. `npm run lint`.
2. `npx tsc -b`.
3. `docker compose -f infra/docker-compose.yml build frontend`.
4. SPA HTTP checks for `/` and `/tutor`.

## Phase 9 Scope

Implemented in Phase 9:

1. `/admin` dashboard for ADMIN users.
2. `/admin/courses` course creation, listing, and delete actions.
3. `/admin/courses/:courseId/edit` course editing, chapter maintenance, and knowledge point maintenance.
4. `/admin/documents` now checks ADMIN role before loading admin APIs.
5. Header and Home page expose Admin entry only for ADMIN users.

Verified:

1. `npm run lint`.
2. `npx tsc -b`.
3. `npm run build`.

Note: native Windows `npm run build` passed during the latest Phase 9 verification.
