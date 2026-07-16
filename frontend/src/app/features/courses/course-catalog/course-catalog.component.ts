import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatButtonModule } from '@angular/material/button';
import { CourseService } from '../../../core/services/course.service';
import { Course } from '../../../core/models/course.model';

const CATEGORIES = ['Programming', 'DevOps', 'Design', 'Data Science', 'Business'];

@Component({
  selector: 'app-course-catalog',
  standalone: true,
  imports: [
    CommonModule, RouterModule, FormsModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatIconModule, MatChipsModule, MatButtonModule
  ],
  templateUrl: './course-catalog.component.html',
  styleUrl: './course-catalog.component.scss'
})
export class CourseCatalogComponent implements OnInit {
  courses: Course[] = [];
  categories = CATEGORIES;
  searchTerm = '';
  selectedCategory = '';
  loading = true;

  constructor(private courseService: CourseService) {}

  ngOnInit(): void {
    this.loadCourses();
  }

  loadCourses(): void {
    this.loading = true;
    this.courseService.getAllCourses(this.selectedCategory, this.searchTerm).subscribe({
      next: (courses) => { this.courses = courses; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  onSearch(): void {
    this.loadCourses();
  }

  selectCategory(cat: string): void {
    this.selectedCategory = this.selectedCategory === cat ? '' : cat;
    this.loadCourses();
  }
}
