package com.example.online_exam_portal.reposirty;

import com.example.online_exam_portal.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByExam_Id(Long examId);
}