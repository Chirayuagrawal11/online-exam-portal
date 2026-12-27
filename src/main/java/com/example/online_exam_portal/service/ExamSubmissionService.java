
package com.example.online_exam_portal.service;

import com.example.online_exam_portal.dto.*;
import com.example.online_exam_portal.entity.*;
import com.example.online_exam_portal.reposirty.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ExamSubmissionService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;
    private final StudentRepository studentRepository;
    private final StudentActivityRepository activityRepository;

    public ExamSubmissionService(
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            ResultRepository resultRepository,
            StudentRepository studentRepository,
            StudentActivityRepository activityRepository) {

        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
        this.studentRepository = studentRepository;
        this.activityRepository = activityRepository;
    }

    // Send questions without correct answers
    public List<StudentQuestionDTO> getStudentQuestions(Long examId) {

        examRepository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found"));

        return questionRepository.findByExam_Id(examId)
                .stream()
                .map(q -> new StudentQuestionDTO(
                        q.getId(),
                        q.getQuestionTitle(),
                        q.getOptionA(),
                        q.getOptionB(),
                        q.getOptionC(),
                        q.getOptionD()
                ))
                .toList();
    }

    // Check answers and save marks
    @Transactional
    public ResultResponseDTO submitExam(
            Long examId,
            ExamSubmissionDTO submission) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found"));

        if (submission.studentId() == null ||
                submission.studentId() <= 0) {
            throw new RuntimeException("Invalid student ID");
        }

        Student student = studentRepository.findById(
                submission.studentId()
        ).orElseThrow(() ->
                new RuntimeException("Student not found"));

        if (resultRepository.existsByStudentIdAndExamId(
                submission.studentId(), examId)) {

            Result existingResult = resultRepository
                    .findByStudentIdAndExamId(
                            submission.studentId(), examId)
                    .orElseThrow(() ->
                            new RuntimeException("Result not found"));

            return new ResultResponseDTO(
                    exam.getId(),
                    exam.getTitle(),
                    existingResult.getMarksObtained(),
                    existingResult.getTotalMarks(),
                    existingResult.getPercentage(),
                    "This exam has already been submitted"
            );
        }

        List<Question> questions =
                questionRepository.findByExam_Id(examId);

        if (questions.isEmpty()) {
            throw new RuntimeException(
                    "This exam has no questions");
        }

        Map<Long, String> answers = submission.answers();

        if (answers == null) {
            throw new RuntimeException("Answers are required");
        }

        double marksPerQuestion =
                exam.getTotalMarks().doubleValue() / questions.size();

        double marks = 0;

        for (Question question : questions) {

            String selectedAnswer =
                    answers.get(question.getId());

            String correctAnswer =
                    question.getCorrectAnswer();

            if (selectedAnswer != null &&
                    correctAnswer != null &&
                    selectedAnswer.trim().equalsIgnoreCase(
                            correctAnswer.trim())) {

                marks += marksPerQuestion;
            }
        }

        marks = Math.round(marks * 100.0) / 100.0;

        double totalMarks = exam.getTotalMarks();

        double percentage =
                Math.round((marks / totalMarks) * 10000.0) / 100.0;

        LocalDateTime submissionTime = LocalDateTime.now();

        // Save result
        Result result = new Result();

        result.setStudentId(student.getId());
        result.setStudentName(student.getName());
        result.setExamId(examId);
        result.setMarksObtained(marks);
        result.setMarks((int) Math.round(marks));
        result.setTotalMarks(totalMarks);
        result.setPercentage(percentage);
        result.setSubmittedAt(submissionTime);

        resultRepository.save(result);

        // Save student activity
        StudentActivity activity = new StudentActivity();

        activity.setStudentId(student.getId());
        activity.setStudentName(student.getName());
        activity.setStudentEmail(student.getEmail());
        activity.setEventType("EXAM_SUBMITTED");
        activity.setExamId(exam.getId());
        activity.setExamTitle(exam.getTitle());
        activity.setEventTime(submissionTime);

        activityRepository.save(activity);

        return new ResultResponseDTO(
                exam.getId(),
                exam.getTitle(),
                marks,
                totalMarks,
                percentage,
                "Submitted Successfully"
        );
    }
}
