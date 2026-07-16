package com.learnhub.courseservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonResponse {
    private Long id;
    private Long courseId;
    private String title;
    private String youtubeVideoId;
    private Integer durationSeconds;
    private Integer sequenceOrder;
}
