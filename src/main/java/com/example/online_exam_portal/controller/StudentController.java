
package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.entity.Student;
import com.example.online_exam_portal.entity.StudentActivity;
import com.example.online_exam_portal.reposirty.StudentRepository;
import com.example.online_exam_portal.reposirty.StudentActivityRepository;
import com.example.online_exam_portal.dto.StudentResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/auth")
@CrossOrigin("*")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentActivityRepository activityRepository;

    /* REGISTER */

    @PostMapping("/register")
    public Student registerStudent(@RequestBody Student student) {

        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        return studentRepository.save(student);
    }

    /* LOGIN */

    @PostMapping("/login")
    public String loginStudent(@RequestBody Student student) {

        Student dbStudent = studentRepository
                .findByEmail(student.getEmail())
                .orElse(null);

        if (dbStudent != null &&
                dbStudent.getPassword() != null &&
                dbStudent.getPassword().equals(student.getPassword())) {

            // Save successful login activity
            StudentActivity activity = new StudentActivity();

            activity.setStudentId(dbStudent.getId());
            activity.setStudentName(dbStudent.getName());
            activity.setStudentEmail(dbStudent.getEmail());
            activity.setEventType("LOGIN");
            activity.setEventTime(LocalDateTime.now());

            activityRepository.save(activity);

            return "Login Success";
        }

        return "Invalid Email or Password";
    }

    /* GET STUDENT */

    @GetMapping("/student/{name}")
    public Student getStudent(@PathVariable String name) {

        return studentRepository.findByName(name);
    }

    @GetMapping("/student-by-email/{email}")
    public Student getStudentByEmail(@PathVariable String email) {

        return studentRepository.findByEmail(email)
                .orElse(null);
    }

    @GetMapping("/students")
    public List<StudentResponseDTO> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(student -> new StudentResponseDTO(
                        student.getId(),
                        student.getName(),
                        student.getEmail()
                ))
                .toList();
    }


}
