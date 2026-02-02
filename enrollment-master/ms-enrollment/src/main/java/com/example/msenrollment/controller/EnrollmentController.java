package com.example.msenrollment.controller;

import com.example.msenrollment.entity.Enrollment;
import com.example.msenrollment.repository.EnrollmentRepository;
import com.example.msenrollment.service.EnrollmentService;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@AllArgsConstructor
@RestController
public class EnrollmentController {
    final EnrollmentRepository enrollmentRepository;
    final EnrollmentService enrollmentService;
    @GetMapping("/enrollments")
    public List<Enrollment> getEnrollments() {
        return enrollmentService.getEnrollments();
    }
    @PostMapping("/saveEnrollment")
    public Enrollment saveEnrollment(@RequestBody Enrollment enrollment) {
        return enrollmentService.setEnrollment(enrollment);
    }
    @GetMapping("/enrollments/{id}")
    public Enrollment getEnrollment(@PathVariable Long id) {
        return enrollmentRepository.findById(id).get();
    }


}
