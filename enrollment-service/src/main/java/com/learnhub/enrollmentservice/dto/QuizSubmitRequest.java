package com.learnhub.enrollmentservice.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class QuizSubmitRequest {

    @NotEmpty(message = "At least one answer is required")
    private List<AnswerDto> answers;

    @Data
    public static class AnswerDto {
        private Long questionId;
        private String selectedOption;
    }
}
