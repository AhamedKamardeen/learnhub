# LearnHub Frontend (Angular 17 + Angular Material)

Standalone components, signal-based auth state, talks ONLY to the API Gateway (`:8080`) —
never directly to user-service/course-service/enrollment-service.

## Setup

```bash
npm install
ng serve
```

App runs at `http://localhost:4200`. Make sure the backend is running first:
Discovery Server → User/Course/Enrollment Services → API Gateway (see backend README).

## Structure

```
src/app/
├── core/
│   ├── models/          TypeScript interfaces matching backend DTOs
│   ├── services/         AuthService, CourseService, EnrollmentService (all HTTP calls)
│   ├── interceptors/      auth.interceptor.ts - attaches JWT to every request
│   └── guards/            authGuard, instructorGuard - route protection
├── shared/
│   └── navbar/            top nav, shown on every page
└── features/
    ├── auth/              login, register
    ├── home/              landing page with featured courses
    ├── courses/           catalog (search/filter) + course detail + enroll
    ├── learning/           my-learning dashboard, lesson-player, quiz, certificate
    └── instructor/         dashboard, create-course, manage-course (lessons/quiz/students)
```

## Key flows to test end-to-end

1. Register as INSTRUCTOR → Create Course → Add Lesson (paste YouTube URL) → Add Quiz Question
2. Register as STUDENT (separate browser/incognito) → Browse Courses → Enroll
3. Watch lesson → Mark Complete (repeat for all lessons) → Take Quiz → Submit
4. If passed (70%+) → Download Certificate (PDF)
5. Back on instructor account → Manage Course → "Students" tab shows enrollment + progress

## Notes

- Auth state lives in Angular signals (`AuthService.currentUser`), backed by `localStorage`
  for persistence across refreshes — not NgRx, kept intentionally simple for this project size.
- All routes are lazy-loaded (`loadComponent`) — good habit for bundle size, and pairs well
  with your Docker phase (smaller initial JS payload to serve from the container).
- `environment.ts` hardcodes the Gateway URL. For a production build later, add
  `environment.prod.ts` with the real deployed Gateway URL and wire it into `angular.json`
  file replacements — a good exercise once you reach the CI/CD phase.
- Not compiled/tested in the sandbox that generated it (no npm registry access there) —
  run `npm install` and fix whatever surfaces, same as the backend.
