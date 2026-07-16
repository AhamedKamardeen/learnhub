package com.learnhub.courseservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private Long instructorId;
    private String thumbnailUrl;
    private Integer lessonCount;
    private List<LessonResponse> lessons;
    private LocalDateTime createdAt;
}
