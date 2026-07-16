export interface Lesson {
  id: number;
  courseId: number;
  title: string;
  youtubeVideoId: string;
  durationSeconds: number;
  sequenceOrder: number;
}

export interface Course {
  id: number;
  title: string;
  description: string;
  category: string;
  instructorId: number;
  thumbnailUrl?: string;
  lessonCount: number;
  lessons: Lesson[];
  createdAt: string;
}

export interface CourseRequest {
  title: string;
  description: string;
  category: string;
  thumbnailUrl?: string;
}

export interface LessonRequest {
  title: string;
  youtubeUrl: string;
  sequenceOrder?: number;
}

export interface QuizQuestion {
  id: number;
  courseId: number;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
}

export interface QuizQuestionRequest {
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctOption: string;
}
