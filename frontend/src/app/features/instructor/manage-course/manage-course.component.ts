import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { MatRadioModule } from '@angular/material/radio';
import { MatTableModule } from '@angular/material/table';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { CourseService } from '../../../core/services/course.service';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { Course } from '../../../core/models/course.model';
import { StudentEnrollmentSummary } from '../../../core/models/enrollment.model';

@Component({
  selector: 'app-manage-course',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatListModule,
    MatIconModule, MatTabsModule, MatRadioModule, MatTableModule, MatProgressBarModule
  ],
  templateUrl: './manage-course.component.html',
  styleUrl: './manage-course.component.scss'
})
export class ManageCourseComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private fb = inject(FormBuilder);
  private courseService = inject(CourseService);
  private enrollmentService = inject(EnrollmentService);

  course: Course | null = null;
  students: StudentEnrollmentSummary[] = [];
  loading = true;
  courseId!: number;

  studentColumns = ['name', 'email', 'status', 'progress'];

  lessonForm = this.fb.group({
    title: ['', Validators.required],
    youtubeUrl: ['', Validators.required]
  });
  addingLesson = false;
  lessonError = '';

  quizForm = this.fb.group({
    questionText: ['', Validators.required],
    optionA: ['', Validators.required],
    optionB: ['', Validators.required],
    optionC: ['', Validators.required],
    optionD: ['', Validators.required],
    correctOption: ['A', Validators.required]
  });
  addingQuestion = false;
  quizError = '';

  ngOnInit(): void {
    this.courseId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadCourse();
    this.loadStudents();
  }

  loadCourse(): void {
    this.courseService.getCourseById(this.courseId).subscribe({
      next: (course) => { this.course = course; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  loadStudents(): void {
    this.enrollmentService.getStudentsForCourse(this.courseId).subscribe({
      next: (students) => { this.students = students; },
      error: () => { /* no enrollments yet, ignore */ }
    });
  }

  addLesson(): void {
    if (this.lessonForm.invalid) return;

    this.addingLesson = true;
    this.lessonError = '';

    this.courseService.addLesson(this.courseId, this.lessonForm.getRawValue() as any).subscribe({
      next: () => {
        this.addingLesson = false;
        this.lessonForm.reset();
        this.loadCourse();
      },
      error: (err) => {
        this.addingLesson = false;
        this.lessonError = err?.error?.message || 'Could not add lesson - check the YouTube URL.';
      }
    });
  }

  addQuestion(): void {
    if (this.quizForm.invalid) return;

    this.addingQuestion = true;
    this.quizError = '';

    this.courseService.addQuizQuestion(this.courseId, this.quizForm.getRawValue() as any).subscribe({
      next: () => {
        this.addingQuestion = false;
        this.quizForm.reset({ correctOption: 'A' });
      },
      error: (err) => {
        this.addingQuestion = false;
        this.quizError = err?.error?.message || 'Could not add question.';
      }
    });
  }
}