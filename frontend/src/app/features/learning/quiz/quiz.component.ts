import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatRadioModule } from '@angular/material/radio';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CourseService } from '../../../core/services/course.service';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { Enrollment, QuizResult } from '../../../core/models/enrollment.model';
import { QuizQuestion } from '../../../core/models/course.model';

@Component({
  selector: 'app-quiz',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule, MatCardModule, MatRadioModule, MatButtonModule, MatIconModule],
  templateUrl: './quiz.component.html',
  styleUrl: './quiz.component.scss'
})
export class QuizComponent implements OnInit {
  enrollment: Enrollment | null = null;
  questions: QuizQuestion[] = [];
  answers: Record<number, string> = {};
  loading = true;
  submitting = false;
  result: QuizResult | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private courseService: CourseService,
    private enrollmentService: EnrollmentService
  ) {}

  ngOnInit(): void {
    const enrollmentId = Number(this.route.snapshot.paramMap.get('enrollmentId'));

    this.enrollmentService.getEnrollment(enrollmentId).subscribe({
      next: (enrollment) => {
        this.enrollment = enrollment;
        this.courseService.getQuiz(enrollment.courseId).subscribe({
          next: (questions) => { this.questions = questions; this.loading = false; },
          error: () => { this.loading = false; }
        });
      },
      error: () => { this.loading = false; }
    });
  }

  get allAnswered(): boolean {
    return this.questions.length > 0 && this.questions.every(q => this.answers[q.id]);
  }

  submitQuiz(): void {
    if (!this.enrollment || !this.allAnswered) return;

    this.submitting = true;
    const answers = this.questions.map(q => ({ questionId: q.id, selectedOption: this.answers[q.id] }));

    this.enrollmentService.submitQuiz(this.enrollment.id, { answers }).subscribe({
      next: (result) => { this.result = result; this.submitting = false; },
      error: () => { this.submitting = false; }
    });
  }

  goToCertificate(): void {
    if (this.enrollment) {
      this.router.navigate(['/certificate', this.enrollment.id]);
    }
  }

  retry(): void {
    this.result = null;
    this.answers = {};
  }
}
