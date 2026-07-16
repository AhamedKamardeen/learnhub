package com.learnhub.courseservice.controller;

import com.learnhub.courseservice.dto.*;
import com.learnhub.courseservice.security.JwtUtil;
import com.learnhub.courseservice.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(courseService.getAllCourses(category, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(@RequestHeader("Authorization") String authHeader,
                                                         @Valid @RequestBody CourseRequest request) {
        Long instructorId = extractUserId(authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(instructorId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(@PathVariable Long id,
                                                         @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/lessons")
    public ResponseEntity<LessonResponse> addLesson(@PathVariable Long id,
                                                      @Valid @RequestBody LessonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.addLesson(id, request));
    }

    @GetMapping("/{id}/lessons")
    public ResponseEntity<List<LessonResponse>> getLessons(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getLessonsByCourse(id));
    }

    @PostMapping("/{id}/quiz")
    public ResponseEntity<QuizQuestionWithAnswerResponse> addQuizQuestion(@PathVariable Long id,
                                                                           @Valid @RequestBody QuizQuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.addQuizQuestion(id, request));
    }

    @GetMapping("/{id}/quiz")
    public ResponseEntity<List<QuizQuestionResponse>> getQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getQuizForStudent(id));
    }

    /** Internal endpoint - called by Enrollment Service to grade a quiz submission. Not exposed to frontend. */
    @GetMapping("/{id}/quiz/internal")
    public ResponseEntity<List<QuizQuestionWithAnswerResponse>> getQuizWithAnswers(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getQuizWithAnswers(id));
    }

    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<CourseResponse>> getCoursesByInstructor(@PathVariable Long instructorId) {
        return ResponseEntity.ok(courseService.getCoursesByInstructor(instructorId));
    }

    private Long extractUserId(String authHeader) {
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }
}
