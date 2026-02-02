package com.example.msstudent.controller;

import com.example.msstudent.entity.Student;
import com.example.msstudent.repository.StudentRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@AllArgsConstructor
@RestController
public class StudentController {
    StudentRepository studentRepository;
    @GetMapping("/students")
    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    @GetMapping("/students/{id}")
    public Student findById(@PathVariable Long id) {
        return studentRepository.findById(id).get();
    }

    @PostMapping("/addStudent")
    public Student addStudent(@RequestBody Student student) {
        return studentRepository.save(student);
    }
}
