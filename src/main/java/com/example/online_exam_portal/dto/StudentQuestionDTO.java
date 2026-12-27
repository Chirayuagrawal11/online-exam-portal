
package com.example.online_exam_portal.dto;

public record StudentQuestionDTO(
        Long id,
        String questionTitle,
        String optionA,
        String optionB,
        String optionC,
        String optionD
) {
}
