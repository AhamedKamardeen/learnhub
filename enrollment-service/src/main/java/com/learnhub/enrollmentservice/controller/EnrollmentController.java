package com.learnhub.enrollmentservice.controller;

import com.learnhub.enrollmentservice.dto.*;
import com.learnhub.enrollmentservice.security.JwtUtil;
import com.learnhub.enrollmentservice.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<EnrollmentResponse> enroll(@RequestHeader("Authorization") String authHeader,
                                                       @Valid @RequestBody EnrollRequest request) {
        Long studentId = extractUserId(authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(studentId, request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments(@RequestHeader("Authorization") String authHeader) {
        Long studentId = extractUserId(authHeader);
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getEnrollment(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentById(id));
    }

    @PutMapping("/{enrollmentId}/lessons/{lessonId}/complete")
    public ResponseEntity<EnrollmentResponse> markLessonComplete(@PathVariable Long enrollmentId,
                                                                   @PathVariable Long lessonId) {
        return ResponseEntity.ok(enrollmentService.markLessonComplete(enrollmentId, lessonId));
    }

    @PostMapping("/{enrollmentId}/quiz/submit")
    public ResponseEntity<QuizResultResponse> submitQuiz(@PathVariable Long enrollmentId,
                                                           @Valid @RequestBody QuizSubmitRequest request) {
        return ResponseEntity.ok(enrollmentService.submitQuiz(enrollmentId, request));
    }

    @GetMapping("/{enrollmentId}/certificate")
    public ResponseEntity<byte[]> getCertificate(@PathVariable Long enrollmentId) {
        byte[] pdf = enrollmentService.getCertificate(enrollmentId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate.pdf")
                .body(pdf);
    }

    @GetMapping("/course/{courseId}/students")
    public ResponseEntity<List<StudentEnrollmentSummary>> getStudentsForCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getStudentsForCourse(courseId));
    }

    private Long extractUserId(String authHeader) {
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }
}
