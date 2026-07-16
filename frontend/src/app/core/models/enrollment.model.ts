export type EnrollmentStatus = 'IN_PROGRESS' | 'COMPLETED';

export interface Enrollment {
  id: number;
  studentId: number;
  courseId: number;
  courseTitle: string;
  status: EnrollmentStatus;
  completedLessons: number;
  totalLessons: number;
  progressPercent: number;
  enrolledAt: string;
  completedAt?: string;
}

export interface QuizAnswer {
  questionId: number;
  selectedOption: string;
}

export interface QuizSubmitRequest {
  answers: QuizAnswer[];
}

export interface QuizResult {
  attemptId: number;
  score: number;
  passed: boolean;
}

export interface StudentEnrollmentSummary {
  studentId: number;
  studentName: string;
  studentEmail: string;
  status: EnrollmentStatus;
  progressPercent: number;
}
