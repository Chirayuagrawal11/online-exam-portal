package com.example.online_exam_portal.reposirty;

import com.example.online_exam_portal.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {

}
