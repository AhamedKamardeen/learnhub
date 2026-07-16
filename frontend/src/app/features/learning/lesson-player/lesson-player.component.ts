import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { forkJoin } from 'rxjs';
import { CourseService } from '../../../core/services/course.service';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { Course, Lesson } from '../../../core/models/course.model';
import { Enrollment } from '../../../core/models/enrollment.model';

@Component({
  selector: 'app-lesson-player',
  standalone: true,
  imports: [CommonModule, RouterModule, MatListModule, MatIconModule, MatButtonModule, MatProgressBarModule],
  templateUrl: './lesson-player.component.html',
  styleUrl: './lesson-player.component.scss'
})
export class LessonPlayerComponent implements OnInit {
  enrollment: Enrollment | null = null;
  course: Course | null = null;
  activeLesson: Lesson | null = null;
  activeVideoUrl: SafeResourceUrl | null = null;
  loading = true;
  marking = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private courseService: CourseService,
    private enrollmentService: EnrollmentService,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    const enrollmentId = Number(this.route.snapshot.paramMap.get('enrollmentId'));

    this.enrollmentService.getEnrollment(enrollmentId).subscribe({
      next: (enrollment) => {
        this.enrollment = enrollment;
        this.courseService.getCourseById(enrollment.courseId).subscribe({
          next: (course) => {
            this.course = course;
            this.loading = false;
            if (course.lessons.length > 0) {
              this.selectLesson(course.lessons[0]);
            }
          },
          error: () => { this.loading = false; }
        });
      },
      error: () => { this.loading = false; }
    });
  }

  selectLesson(lesson: Lesson): void {
    this.activeLesson = lesson;
    const url = `https://www.youtube.com/embed/${lesson.youtubeVideoId}`;
    this.activeVideoUrl = this.sanitizer.bypassSecurityTrustResourceUrl(url);
  }

  markComplete(): void {
    if (!this.enrollment || !this.activeLesson) return;

    this.marking = true;
    this.enrollmentService.markLessonComplete(this.enrollment.id, this.activeLesson.id).subscribe({
      next: (updated) => {
        this.enrollment = updated;
        this.marking = false;
      },
      error: () => { this.marking = false; }
    });
  }

  goToQuiz(): void {
    if (this.enrollment) {
      this.router.navigate(['/quiz', this.enrollment.id]);
    }
  }

  get allLessonsWatched(): boolean {
    return !!this.enrollment && this.enrollment.totalLessons > 0
      && this.enrollment.completedLessons >= this.enrollment.totalLessons;
  }
}
