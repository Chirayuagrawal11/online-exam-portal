
package com.example.online_exam_portal.reposirty;

import com.example.online_exam_portal.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ResultRepository
        extends JpaRepository<Result, Long> {

    List<Result> findByStudentId(Long studentId);
    Optional<Result> findByStudentIdAndExamId(Long studentId, Long examId);
    boolean existsByStudentIdAndExamId(
            Long studentId,
            Long examId
    );
}
