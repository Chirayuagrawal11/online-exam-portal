
package com.example.online_exam_portal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;

    private String studentName;

    private Long examId;

    // Old database column
    private int marks;

    // New result fields
    private double marksObtained;

    private double totalMarks;

    private double percentage;

    private LocalDateTime submittedAt;
}
