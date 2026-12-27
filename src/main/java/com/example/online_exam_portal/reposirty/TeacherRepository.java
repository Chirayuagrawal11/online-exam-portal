
package com.example.online_exam_portal.reposirty;

import com.example.online_exam_portal.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeacherRepository
        extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByEmail(String email);
}
