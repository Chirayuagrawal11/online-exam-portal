
package com.example.online_exam_portal.service;

import com.example.online_exam_portal.entity.Exam;
import com.example.online_exam_portal.entity.Question;
import com.example.online_exam_portal.reposirty.ExamRepository;
import com.example.online_exam_portal.reposirty.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            ExamRepository examRepository) {
        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
    }

    public Question addQuestion(Long examId, Question question) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found"));

        question.setExam(exam);

        return questionRepository.save(question);
    }

    public List<Question> getQuestionsByExam(Long examId) {
        return questionRepository.findByExam_Id(examId);
    }
}
