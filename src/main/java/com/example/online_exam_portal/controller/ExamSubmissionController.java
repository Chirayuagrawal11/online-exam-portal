
package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.dto.*;
import com.example.online_exam_portal.entity.*;
import com.example.online_exam_portal.reposirty.*;
import com.example.online_exam_portal.service.ExamSubmissionService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/exams")
public class ExamSubmissionController {

    private final ExamSubmissionService submissionService;
    private final ResultRepository resultRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;
    private final StudentActivityRepository activityRepository;

    public ExamSubmissionController(
            ExamSubmissionService submissionService,
            ResultRepository resultRepository,
            ExamRepository examRepository,
            StudentRepository studentRepository,
            StudentActivityRepository activityRepository) {

        this.submissionService = submissionService;
        this.resultRepository = resultRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
        this.activityRepository = activityRepository;
    }

    // Validate exam date
    private void validateExamDate(Exam exam) {

        LocalDate today = LocalDate.now(
                ZoneId.of("Asia/Kolkata")
        );

        LocalDate examDate = exam.getExamDate();

        if (examDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exam date is not scheduled"
            );
        }

        if (examDate.isAfter(today)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This exam has not started yet"
            );
        }

        if (examDate.isBefore(today)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This exam has expired"
            );
        }
    }

    // Record exam start
    @PostMapping("/{examId}/start")
    public String startExam(
            @PathVariable Long examId,
            @RequestBody ExamStartDTO request) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Exam not found"
                        ));

        Student student = studentRepository.findById(
                request.studentId()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        // Prevent completed exam from restarting
        if (resultRepository.existsByStudentIdAndExamId(
                student.getId(), examId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already completed this exam"
            );
        }

        // Prevent early or expired exam attempts
        validateExamDate(exam);

        StudentActivity activity = new StudentActivity();

        activity.setStudentId(student.getId());
        activity.setStudentName(student.getName());
        activity.setStudentEmail(student.getEmail());
        activity.setEventType("EXAM_STARTED");
        activity.setExamId(exam.getId());
        activity.setExamTitle(exam.getTitle());
        activity.setEventTime(LocalDateTime.now());

        activityRepository.save(activity);

        return "Exam started successfully";
    }

    // Student gets questions without correct answers
    @GetMapping("/{examId}/student-questions")
    public List<StudentQuestionDTO> getStudentQuestions(
            @PathVariable Long examId) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Exam not found"
                        ));

        validateExamDate(exam);

        return submissionService.getStudentQuestions(examId);
    }

    // Student submits answers
    @PostMapping("/{examId}/submit")
    public ResultResponseDTO submitExam(
            @PathVariable Long examId,
            @RequestBody ExamSubmissionDTO submission) {

        return submissionService.submitExam(examId, submission);
    }

    // Student views saved results
    @GetMapping("/results/student/{studentId}")
    public List<Result> getStudentResults(
            @PathVariable Long studentId) {

        return resultRepository.findByStudentId(studentId);
    }
}
