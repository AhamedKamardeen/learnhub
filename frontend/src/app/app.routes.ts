import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { instructorGuard } from './core/guards/instructor.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./features/home/home.component').then(m => m.HomeComponent)
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'courses',
    loadComponent: () => import('./features/courses/course-catalog/course-catalog.component').then(m => m.CourseCatalogComponent)
  },
  {
    path: 'courses/:id',
    loadComponent: () => import('./features/courses/course-detail/course-detail.component').then(m => m.CourseDetailComponent)
  },
  {
    path: 'my-learning',
    loadComponent: () => import('./features/learning/my-learning/my-learning.component').then(m => m.MyLearningComponent),
    canActivate: [authGuard]
  },
  {
    path: 'learn/:enrollmentId',
    loadComponent: () => import('./features/learning/lesson-player/lesson-player.component').then(m => m.LessonPlayerComponent),
    canActivate: [authGuard]
  },
  {
    path: 'quiz/:enrollmentId',
    loadComponent: () => import('./features/learning/quiz/quiz.component').then(m => m.QuizComponent),
    canActivate: [authGuard]
  },
  {
    path: 'certificate/:enrollmentId',
    loadComponent: () => import('./features/learning/certificate/certificate.component').then(m => m.CertificateComponent),
    canActivate: [authGuard]
  },
  {
    path: 'instructor',
    loadComponent: () => import('./features/instructor/instructor-dashboard/instructor-dashboard.component').then(m => m.InstructorDashboardComponent),
    canActivate: [authGuard, instructorGuard]
  },
  {
    path: 'instructor/create-course',
    loadComponent: () => import('./features/instructor/create-course/create-course.component').then(m => m.CreateCourseComponent),
    canActivate: [authGuard, instructorGuard]
  },
  {
    path: 'instructor/manage-course/:id',
    loadComponent: () => import('./features/instructor/manage-course/manage-course.component').then(m => m.ManageCourseComponent),
    canActivate: [authGuard, instructorGuard]
  },
  {
    path: '**',
    redirectTo: ''
  }
];
