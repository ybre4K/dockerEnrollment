package com.example.msenrollment.feign;

import com.example.msenrollment.modele.Student;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ms-student")
public interface StudentFeign {
    @GetMapping("/students")
    List<Student> getStudents();
    @GetMapping("/students/{id}")
    Student getStudent(@PathVariable Long id);
}
