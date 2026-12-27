
package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.entity.Teacher;
import com.example.online_exam_portal.reposirty.TeacherRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@RestController
@RequestMapping("/teacher-auth")
@CrossOrigin("*")
public class TeacherController {

    @Autowired
    private TeacherRepository teacherRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // TEACHER REGISTRATION

    @PostMapping("/register")
    public ResponseEntity<?> registerTeacher(
            @RequestBody Teacher teacher) {

        if (teacher.getName() == null ||
                teacher.getEmail() == null ||
                teacher.getPassword() == null ||
                teacher.getName().isBlank() ||
                teacher.getEmail().isBlank() ||
                teacher.getPassword().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "All fields are required"));
        }

        if (teacherRepository.findByEmail(
                teacher.getEmail()).isPresent()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already registered"));
        }

        teacher.setPassword(
                passwordEncoder.encode(teacher.getPassword()));

        Teacher savedTeacher = teacherRepository.save(teacher);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Teacher registered successfully",
                        "id", savedTeacher.getId()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginTeacher(
            @RequestBody Teacher teacher) {

        Teacher dbTeacher = teacherRepository
                .findByEmail(teacher.getEmail())
                .orElse(null);

        if (dbTeacher != null &&
                passwordEncoder.matches(
                        teacher.getPassword(),
                        dbTeacher.getPassword())) {

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Login successful",
                            "id", dbTeacher.getId(),
                            "name", dbTeacher.getName(),
                            "email", dbTeacher.getEmail()
                    )
            );
        }

        return ResponseEntity.status(401)
                .body(Map.of("message",
                        "Invalid Email or Password"));
    }

}
