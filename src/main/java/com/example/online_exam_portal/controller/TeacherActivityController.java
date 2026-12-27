package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.dto.TeacherActivitySummaryDTO;
import com.example.online_exam_portal.entity.StudentActivity;
import com.example.online_exam_portal.entity.Exam;
import com.example.online_exam_portal.reposirty.StudentActivityRepository;
import com.example.online_exam_portal.reposirty.StudentRepository;
import com.example.online_exam_portal.reposirty.ExamRepository;
import com.example.online_exam_portal.reposirty.ResultRepository;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/teacher")
@CrossOrigin("*")
public class TeacherActivityController {

    private final StudentActivityRepository activityRepository;
    private final StudentRepository studentRepository;
    private final ExamRepository examRepository;
    private final ResultRepository resultRepository;

    public TeacherActivityController(
            StudentActivityRepository activityRepository,
            StudentRepository studentRepository,
            ExamRepository examRepository,
            ResultRepository resultRepository) {

        this.activityRepository = activityRepository;
        this.studentRepository = studentRepository;
        this.examRepository = examRepository;
        this.resultRepository = resultRepository;
    }

    // Get dashboard activity summary
    @GetMapping("/activity/summary")
    public TeacherActivitySummaryDTO getSummary() {

        return new TeacherActivitySummaryDTO(
                studentRepository.count(),
                activityRepository.countByEventType("LOGIN"),
                activityRepository.countUniqueStudentsByEventType("LOGIN"),
                activityRepository.countByEventType("EXAM_STARTED"),
                activityRepository.countByEventType("EXAM_SUBMITTED")
        );
    }

    // Get all student activity
    @GetMapping("/activity")
    public List<StudentActivity> getActivities() {

        return activityRepository
                .findAllByOrderByEventTimeDesc();
    }

    // Get student attendance
    @GetMapping("/attendance")
    public List<StudentActivity> getAttendance(
            @RequestParam LocalDate date) {

        return activityRepository.findAttendanceByDate(date);
    }

    // Get all student exam results
    @GetMapping("/results")
    public List<Map<String, Object>> getResults() {

        return resultRepository.findAll()
                .stream()
                .map(result -> {

                    Map<String, Object> data = new HashMap<>();

                    data.put("id", result.getId());
                    data.put("studentId", result.getStudentId());
                    data.put("studentName", result.getStudentName());
                    data.put("examId", result.getExamId());

                    String examTitle = result.getExamId() == null
                            ? "Unknown Exam"
                            : examRepository.findById(result.getExamId())
                            .map(Exam::getTitle)
                            .orElse("Unknown Exam");

                    data.put("examTitle", examTitle);
                    data.put("marksObtained", result.getMarksObtained());
                    data.put("totalMarks", result.getTotalMarks());
                    data.put("percentage", result.getPercentage());
                    data.put("submittedAt", result.getSubmittedAt());

                    return data;
                })
                .toList();
    }
}