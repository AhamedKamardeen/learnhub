package com.learnhub.enrollmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentEnrollmentSummary {
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String status;
    private Integer progressPercent;
}
