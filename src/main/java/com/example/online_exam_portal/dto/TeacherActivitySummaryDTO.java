
package com.example.online_exam_portal.dto;

public record TeacherActivitySummaryDTO(
        long totalStudents,
        long totalLogins,
        long uniqueLoggedInStudents,
        long examsStarted,
        long examsSubmitted
) {
}
