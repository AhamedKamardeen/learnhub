import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Course, CourseRequest, Lesson, LessonRequest, QuizQuestion, QuizQuestionRequest } from '../models/course.model';

@Injectable({ providedIn: 'root' })
export class CourseService {
  private baseUrl = `${environment.apiBaseUrl}/api/courses`;

  constructor(private http: HttpClient) {}

  getAllCourses(category?: string, search?: string): Observable<Course[]> {
    let params = new HttpParams();
    if (category) params = params.set('category', category);
    if (search) params = params.set('search', search);
    return this.http.get<Course[]>(this.baseUrl, { params });
  }

  getCourseById(id: number): Observable<Course> {
    return this.http.get<Course>(`${this.baseUrl}/${id}`);
  }

  createCourse(request: CourseRequest): Observable<Course> {
    return this.http.post<Course>(this.baseUrl, request);
  }

  updateCourse(id: number, request: CourseRequest): Observable<Course> {
    return this.http.put<Course>(`${this.baseUrl}/${id}`, request);
  }

  deleteCourse(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  addLesson(courseId: number, request: LessonRequest): Observable<Lesson> {
    return this.http.post<Lesson>(`${this.baseUrl}/${courseId}/lessons`, request);
  }

  getLessons(courseId: number): Observable<Lesson[]> {
    return this.http.get<Lesson[]>(`${this.baseUrl}/${courseId}/lessons`);
  }

  addQuizQuestion(courseId: number, request: QuizQuestionRequest): Observable<QuizQuestion> {
    return this.http.post<QuizQuestion>(`${this.baseUrl}/${courseId}/quiz`, request);
  }

  getQuiz(courseId: number): Observable<QuizQuestion[]> {
    return this.http.get<QuizQuestion[]>(`${this.baseUrl}/${courseId}/quiz`);
  }

  getCoursesByInstructor(instructorId: number): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.baseUrl}/instructor/${instructorId}`);
  }
}
