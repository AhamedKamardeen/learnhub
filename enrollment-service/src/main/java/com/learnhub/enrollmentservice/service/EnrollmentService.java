package com.learnhub.enrollmentservice.service;

import com.learnhub.enrollmentservice.client.CourseServiceClient;
import com.learnhub.enrollmentservice.client.UserServiceClient;
import com.learnhub.enrollmentservice.dto.*;
import com.learnhub.enrollmentservice.entity.*;
import com.learnhub.enrollmentservice.exception.CertificateNotAvailableException;
import com.learnhub.enrollmentservice.exception.DuplicateEnrollmentException;
import com.learnhub.enrollmentservice.exception.ResourceNotFoundException;
import com.learnhub.enrollmentservice.repository.EnrollmentRepository;
import com.learnhub.enrollmentservice.repository.LessonProgressRepository;
import com.learnhub.enrollmentservice.repository.QuizAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private static final int PASS_THRESHOLD = 70;

    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final CourseServiceClient courseServiceClient;
    private final UserServiceClient userServiceClient;
    private final CertificateService certificateService;

    @Transactional
    public EnrollmentResponse enroll(Long studentId, EnrollRequest request) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, request.getCourseId())) {
            throw new DuplicateEnrollmentException("Already enrolled in this course");
        }

        // Service-to-service call: verify course exists before creating enrollment
        CourseServiceClient.CourseSummary course = courseServiceClient.getCourse(request.getCourseId());

        Enrollment enrollment = Enrollment.builder()
                .studentId(studentId)
                .courseId(course.getId())
                .status(EnrollmentStatus.IN_PROGRESS)
                .build();

        Enrollment saved = enrollmentRepository.save(enrollment);
        return toResponse(saved, course.getTitle(), course.getTotalLessons());
    }

    public List<EnrollmentResponse> getMyEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(e -> {
                    CourseServiceClient.CourseSummary course = courseServiceClient.getCourse(e.getCourseId());
                    return toResponse(e, course.getTitle(), course.getTotalLessons());
                }).toList();
    }

    public EnrollmentResponse getEnrollmentById(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);
        CourseServiceClient.CourseSummary course = courseServiceClient.getCourse(enrollment.getCourseId());
        return toResponse(enrollment, course.getTitle(), course.getTotalLessons());
    }

    @Transactional
    public EnrollmentResponse markLessonComplete(Long enrollmentId, Long lessonId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);

        LessonProgress progress = lessonProgressRepository.findByEnrollmentIdAndLessonId(enrollmentId, lessonId)
                .orElse(LessonProgress.builder().enrollmentId(enrollmentId).lessonId(lessonId).build());

        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        lessonProgressRepository.save(progress);

        CourseServiceClient.CourseSummary course = courseServiceClient.getCourse(enrollment.getCourseId());

        long completedCount = lessonProgressRepository.countByEnrollmentIdAndCompletedTrue(enrollmentId);
        if (course.getTotalLessons() > 0 && completedCount >= course.getTotalLessons()
                && enrollment.getStatus() == EnrollmentStatus.IN_PROGRESS) {
            // All lessons watched - status still IN_PROGRESS until quiz is passed;
            // course is marked COMPLETED only after passing the quiz (see submitQuiz)
        }

        return toResponse(enrollment, course.getTitle(), course.getTotalLessons());
    }

    @Transactional
    public QuizResultResponse submitQuiz(Long enrollmentId, QuizSubmitRequest request) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);

        List<Map<String, Object>> correctAnswers = courseServiceClient.getQuizWithAnswers(enrollment.getCourseId());

        int total = request.getAnswers().size();
        int correct = 0;

        for (QuizSubmitRequest.AnswerDto answer : request.getAnswers()) {
            boolean isCorrect = correctAnswers.stream().anyMatch(q ->
                    Long.valueOf(q.get("id").toString()).equals(answer.getQuestionId()) &&
                    String.valueOf(q.get("correctOption")).equalsIgnoreCase(answer.getSelectedOption())
            );
            if (isCorrect) correct++;
        }

        int score = total == 0 ? 0 : (int) Math.round((correct * 100.0) / total);
        boolean passed = score >= PASS_THRESHOLD;

        QuizAttempt attempt = QuizAttempt.builder()
                .enrollmentId(enrollmentId)
                .score(score)
                .passed(passed)
                .build();
        QuizAttempt saved = quizAttemptRepository.save(attempt);

        if (passed && enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
            enrollmentRepository.save(enrollment);
        }

        return QuizResultResponse.builder()
                .attemptId(saved.getId())
                .score(score)
                .passed(passed)
                .build();
    }

    public byte[] getCertificate(Long enrollmentId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);

        if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
            throw new CertificateNotAvailableException("Course not yet completed - certificate unavailable");
        }

        CourseServiceClient.CourseSummary course = courseServiceClient.getCourse(enrollment.getCourseId());
        UserServiceClient.UserSummary student = userServiceClient.getUser(enrollment.getStudentId());

        return certificateService.generateCertificate(student.getName(), course.getTitle(), enrollment.getCompletedAt());
    }

    public List<StudentEnrollmentSummary> getStudentsForCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(e -> {
                    UserServiceClient.UserSummary student = userServiceClient.getUser(e.getStudentId());
                    CourseServiceClient.CourseSummary course = courseServiceClient.getCourse(e.getCourseId());
                    long completed = lessonProgressRepository.countByEnrollmentIdAndCompletedTrue(e.getId());
                    int percent = course.getTotalLessons() == 0 ? 0 :
                            (int) Math.round((completed * 100.0) / course.getTotalLessons());
                    return StudentEnrollmentSummary.builder()
                            .studentId(student.getId())
                            .studentName(student.getName())
                            .studentEmail(student.getEmail())
                            .status(e.getStatus().name())
                            .progressPercent(percent)
                            .build();
                }).toList();
    }

    private Enrollment findEnrollmentOrThrow(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));
    }

    private EnrollmentResponse toResponse(Enrollment e, String courseTitle, int totalLessons) {
        long completed = lessonProgressRepository.countByEnrollmentIdAndCompletedTrue(e.getId());
        int percent = totalLessons == 0 ? 0 : (int) Math.round((completed * 100.0) / totalLessons);

        return EnrollmentResponse.builder()
                .id(e.getId())
                .studentId(e.getStudentId())
                .courseId(e.getCourseId())
                .courseTitle(courseTitle)
                .status(e.getStatus().name())
                .completedLessons((int) completed)
                .totalLessons(totalLessons)
                .progressPercent(percent)
                .enrolledAt(e.getEnrolledAt())
                .completedAt(e.getCompletedAt())
                .build();
    }
}
