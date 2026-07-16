package com.learnhub.courseservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QuizQuestionRequest {

    @NotBlank(message = "Question text is required")
    private String questionText;

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    @NotBlank(message = "Correct option is required (A/B/C/D)")
    private String correctOption;
}
