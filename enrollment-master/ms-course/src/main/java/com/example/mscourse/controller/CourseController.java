package com.example.mscourse.controller;

import com.example.mscourse.entity.Course;
import com.example.mscourse.repository.CourseRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
@AllArgsConstructor
@RestController
public class CourseController {
    CourseRepository courseRepository;
    @GetMapping("/courses")
    public List<Course> findAll(){
        return courseRepository.findAll();
    }

    @GetMapping("/courses/{id}")
    public Course findById(@PathVariable Long id){
        return courseRepository.findById(id).get();
    }

    @PostMapping("/addCourse")
    public Course addCourse(@RequestBody Course course){
        return courseRepository.save(course);
    }


}
