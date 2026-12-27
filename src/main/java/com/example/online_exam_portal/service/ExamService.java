
package com.example.online_exam_portal.service;

import com.example.online_exam_portal.entity.Exam;
import com.example.online_exam_portal.entity.Question;
import com.example.online_exam_portal.reposirty.ExamRepository;
import com.example.online_exam_portal.reposirty.QuestionRepository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExamService {

    @Autowired
    private ExamRepository repository;

    @Autowired
    private QuestionRepository questionRepository;

    // Create Exam
    public Exam saveExam(Exam exam) {
        return repository.save(exam);
    }

    // Get All Exams
    public List<Exam> getAllExams() {
        return repository.findAll();
    }

    // Get Exam By ID
    public Exam getExamById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Delete Exam and Its Questions
    @Transactional
    public void deleteExam(Long examId) {

        Exam exam = repository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found"));

        // Find questions belonging to this exam
        List<Question> questions =
                questionRepository.findByExam_Id(examId);

        // Delete questions first
        questionRepository.deleteAll(questions);

        // Delete exam
        repository.delete(exam);
    }
}
