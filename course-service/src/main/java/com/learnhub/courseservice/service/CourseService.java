package com.learnhub.courseservice.service;

import com.learnhub.courseservice.dto.*;
import com.learnhub.courseservice.entity.Course;
import com.learnhub.courseservice.entity.Lesson;
import com.learnhub.courseservice.entity.QuizQuestion;
import com.learnhub.courseservice.exception.ResourceNotFoundException;
import com.learnhub.courseservice.repository.CourseRepository;
import com.learnhub.courseservice.repository.LessonRepository;
import com.learnhub.courseservice.repository.QuizQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final YoutubeService youtubeService;

    @Transactional
    public CourseResponse createCourse(Long instructorId, CourseRequest request) {
        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .thumbnailUrl(request.getThumbnailUrl())
                .instructorId(instructorId)
                .build();

        Course saved = courseRepository.save(course);
        return toResponse(saved);
    }

    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return toResponse(course);
    }

    public List<CourseResponse> getAllCourses(String category, String search) {
        List<Course> courses;
        if (search != null && !search.isBlank()) {
            courses = courseRepository.searchByKeyword(search);
        } else if (category != null && !category.isBlank()) {
            courses = courseRepository.findByCategoryIgnoreCase(category);
        } else {
            courses = courseRepository.findAll();
        }
        return courses.stream().map(this::toResponse).toList();
    }

    public List<CourseResponse> getCoursesByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        if (request.getThumbnailUrl() != null) {
            course.setThumbnailUrl(request.getThumbnailUrl());
        }

        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    @Transactional
    public LessonResponse addLesson(Long courseId, LessonRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        String videoId = youtubeService.extractVideoId(request.getYoutubeUrl());
        Integer duration = youtubeService.fetchDurationSeconds(videoId);

        Lesson lesson = Lesson.builder()
                .course(course)
                .title(request.getTitle())
                .youtubeVideoId(videoId)
                .durationSeconds(duration)
                .sequenceOrder(request.getSequenceOrder() != null ? request.getSequenceOrder() : nextSequence(courseId))
                .build();

        Lesson saved = lessonRepository.save(lesson);
        return toLessonResponse(saved);
    }

    public List<LessonResponse> getLessonsByCourse(Long courseId) {
        return lessonRepository.findByCourseIdOrderBySequenceOrderAsc(courseId)
                .stream().map(this::toLessonResponse).toList();
    }

    @Transactional
    public QuizQuestionWithAnswerResponse addQuizQuestion(Long courseId, QuizQuestionRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        QuizQuestion question = QuizQuestion.builder()
                .course(course)
                .questionText(request.getQuestionText())
                .optionA(request.getOptionA())
                .optionB(request.getOptionB())
                .optionC(request.getOptionC())
                .optionD(request.getOptionD())
                .correctOption(request.getCorrectOption().toUpperCase())
                .build();

        QuizQuestion saved = quizQuestionRepository.save(question);
        return toQuizWithAnswerResponse(saved);
    }

    public List<QuizQuestionResponse> getQuizForStudent(Long courseId) {
        return quizQuestionRepository.findByCourseId(courseId).stream().map(this::toQuizResponse).toList();
    }

    /** Used internally by Enrollment Service to grade quiz submissions. */
    public List<QuizQuestionWithAnswerResponse> getQuizWithAnswers(Long courseId) {
        return quizQuestionRepository.findByCourseId(courseId).stream().map(this::toQuizWithAnswerResponse).toList();
    }

    private int nextSequence(Long courseId) {
        return lessonRepository.findByCourseIdOrderBySequenceOrderAsc(courseId).size() + 1;
    }

    private CourseResponse toResponse(Course course) {
        List<LessonResponse> lessons = course.getLessons() == null ? List.of() :
                course.getLessons().stream().map(this::toLessonResponse).toList();

        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .category(course.getCategory())
                .instructorId(course.getInstructorId())
                .thumbnailUrl(course.getThumbnailUrl())
                .lessonCount(lessons.size())
                .lessons(lessons)
                .createdAt(course.getCreatedAt())
                .build();
    }

    private LessonResponse toLessonResponse(Lesson lesson) {
        return LessonResponse.builder()
                .id(lesson.getId())
                .courseId(lesson.getCourse() != null ? lesson.getCourse().getId() : null)
                .title(lesson.getTitle())
                .youtubeVideoId(lesson.getYoutubeVideoId())
                .durationSeconds(lesson.getDurationSeconds())
                .sequenceOrder(lesson.getSequenceOrder())
                .build();
    }

    private QuizQuestionResponse toQuizResponse(QuizQuestion q) {
        return QuizQuestionResponse.builder()
                .id(q.getId())
                .courseId(q.getCourse().getId())
                .questionText(q.getQuestionText())
                .optionA(q.getOptionA())
                .optionB(q.getOptionB())
                .optionC(q.getOptionC())
                .optionD(q.getOptionD())
                .build();
    }

    private QuizQuestionWithAnswerResponse toQuizWithAnswerResponse(QuizQuestion q) {
        return QuizQuestionWithAnswerResponse.builder()
                .id(q.getId())
                .courseId(q.getCourse().getId())
                .questionText(q.getQuestionText())
                .optionA(q.getOptionA())
                .optionB(q.getOptionB())
                .optionC(q.getOptionC())
                .optionD(q.getOptionD())
                .correctOption(q.getCorrectOption())
                .build();
    }
}
