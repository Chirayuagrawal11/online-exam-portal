
package com.example.online_exam_portal.dto;

public record ResultResponseDTO(
        Long examId,
        String examTitle,
        double marksObtained,
        double totalMarks,
        double percentage,
        String status
) {
}
