import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Enrollment, QuizResult, QuizSubmitRequest, StudentEnrollmentSummary } from '../models/enrollment.model';

@Injectable({ providedIn: 'root' })
export class EnrollmentService {
  private baseUrl = `${environment.apiBaseUrl}/api/enrollments`;

  constructor(private http: HttpClient) {}

  enroll(courseId: number): Observable<Enrollment> {
    return this.http.post<Enrollment>(this.baseUrl, { courseId });
  }

  getMyEnrollments(): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${this.baseUrl}/my`);
  }

  getEnrollment(id: number): Observable<Enrollment> {
    return this.http.get<Enrollment>(`${this.baseUrl}/${id}`);
  }

  markLessonComplete(enrollmentId: number, lessonId: number): Observable<Enrollment> {
    return this.http.put<Enrollment>(`${this.baseUrl}/${enrollmentId}/lessons/${lessonId}/complete`, {});
  }

  submitQuiz(enrollmentId: number, request: QuizSubmitRequest): Observable<QuizResult> {
    return this.http.post<QuizResult>(`${this.baseUrl}/${enrollmentId}/quiz/submit`, request);
  }

  downloadCertificate(enrollmentId: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${enrollmentId}/certificate`, { responseType: 'blob' });
  }

  getStudentsForCourse(courseId: number): Observable<StudentEnrollmentSummary[]> {
    return this.http.get<StudentEnrollmentSummary[]>(`${this.baseUrl}/course/${courseId}/students`);
  }
}
