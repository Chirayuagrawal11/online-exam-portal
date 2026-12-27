package com.example.online_exam_portal.reposirty;

import com.example.online_exam_portal.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);

    Student findByName(String name);
}