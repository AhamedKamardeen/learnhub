package com.learnhub.courseservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LessonRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "YouTube URL is required")
    private String youtubeUrl;

    private Integer sequenceOrder;
}
