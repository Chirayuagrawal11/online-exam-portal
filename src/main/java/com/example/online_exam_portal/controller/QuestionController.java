
package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.entity.Question;
import com.example.online_exam_portal.service.QuestionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exams/{examId}/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // Add Question to an Exam
    @PostMapping
    public Question addQuestion(
            @PathVariable Long examId,
            @RequestBody Question question) {

        return questionService.addQuestion(examId, question);
    }

    // Get All Questions of an Exam
    @GetMapping
    public List<Question> getQuestions(
            @PathVariable Long examId) {

        return questionService.getQuestionsByExam(examId);
    }
}
