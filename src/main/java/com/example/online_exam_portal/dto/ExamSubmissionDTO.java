
package com.example.online_exam_portal.dto;

import java.util.Map;

public record ExamSubmissionDTO(
        Long studentId,
        Map<Long, String> answers
) {
}
