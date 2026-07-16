import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { CourseService } from '../../../core/services/course.service';
import { AuthService } from '../../../core/services/auth.service';
import { Course } from '../../../core/models/course.model';

@Component({
  selector: 'app-instructor-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, MatTableModule, MatIconModule],
  templateUrl: './instructor-dashboard.component.html',
  styleUrl: './instructor-dashboard.component.scss'
})
export class InstructorDashboardComponent implements OnInit {
  courses: Course[] = [];
  loading = true;
  displayedColumns = ['title', 'category', 'lessons', 'actions'];

  constructor(private courseService: CourseService, private auth: AuthService) {}

  ngOnInit(): void {
    const instructorId = this.auth.currentUser()?.userId;
    if (!instructorId) { this.loading = false; return; }

    this.courseService.getCoursesByInstructor(instructorId).subscribe({
      next: (courses) => { this.courses = courses; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }
}
