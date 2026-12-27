
package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.entity.Exam;
import com.example.online_exam_portal.service.ExamService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exams")
public class ExamController {

    @Autowired
    private ExamService service;

    // Create Exam
    @PostMapping
    public Exam saveExam(@RequestBody Exam exam) {
        return service.saveExam(exam);
    }

    // Get All Exams
    @GetMapping
    public List<Exam> getAllExams() {
        return service.getAllExams();
    }

    // Get Exam By ID
    @GetMapping("/{id}")
    public Exam getExamById(@PathVariable Long id) {
        return service.getExamById(id);
    }

    // Delete Exam
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExam(@PathVariable Long id) {

        service.deleteExam(id);

        return ResponseEntity.ok("Exam deleted successfully");
    }
}
