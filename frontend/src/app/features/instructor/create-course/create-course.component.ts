import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { CourseService } from '../../../core/services/course.service';

const CATEGORIES = ['Programming', 'DevOps', 'Design', 'Data Science', 'Business'];

@Component({
  selector: 'app-create-course',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule
  ],
  templateUrl: './create-course.component.html',
  styleUrl: './create-course.component.scss'
})
export class CreateCourseComponent {
  private fb = inject(FormBuilder);
  private courseService = inject(CourseService);
  private router = inject(Router);

  categories = CATEGORIES;

  form = this.fb.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    category: ['', Validators.required],
    thumbnailUrl: ['']
  });

  saving = false;
  errorMessage = '';

  onSubmit(): void {
    if (this.form.invalid) return;

    this.saving = true;
    this.courseService.createCourse(this.form.getRawValue() as any).subscribe({
      next: (course) => {
        this.saving = false;
        this.router.navigate(['/instructor/manage-course', course.id]);
      },
      error: (err) => {
        this.saving = false;
        this.errorMessage = err?.error?.message || 'Could not create course.';
      }
    });
  }
}