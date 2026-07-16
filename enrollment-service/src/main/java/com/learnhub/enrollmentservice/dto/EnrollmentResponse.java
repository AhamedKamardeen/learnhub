package com.learnhub.enrollmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private Long courseId;
    private String courseTitle;
    private String status;
    private Integer completedLessons;
    private Integer totalLessons;
    private Integer progressPercent;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;
}
