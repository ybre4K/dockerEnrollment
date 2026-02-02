package com.example.msenrollment.feign;

import com.example.msenrollment.modele.Course;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "ms-course")
public interface CourseFeign {
    @GetMapping("/courses")
    List<Course> getCourses();

    @GetMapping("/courses/{id}")
    Course getCourse(@PathVariable("id") Long id);
}
