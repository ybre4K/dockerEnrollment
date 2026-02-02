package com.example.msenrollment.service;

import com.example.msenrollment.entity.Enrollment;
import com.example.msenrollment.feign.CourseFeign;
import com.example.msenrollment.feign.StudentFeign;
import com.example.msenrollment.modele.Course;
import com.example.msenrollment.modele.Student;
import com.example.msenrollment.repository.EnrollmentRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Setter
@Getter
@AllArgsConstructor
public class EnrollmentService {
    final private EnrollmentRepository enrollmentRepository;
    final private CourseFeign courseFeign;
    final private StudentFeign studentFeign;
    public List<Enrollment> getEnrollments() {
        List<Enrollment> newEnrollments = enrollmentRepository.findAll();
        List<Course> courses =courseFeign.getCourses();
        List<Student> students =studentFeign.getStudents();
        for (Enrollment enrollment : newEnrollments) {
            for(Student student : students) {
                if(enrollment.getStudentId().equals(student.getId())) {
                    enrollment.setStudent(student);
                }
            }
            for(Course course : courses) {
                if(enrollment.getCourseId().equals(course.getId())) {
                    enrollment.setCourse(course);
                }
            }
        }
        return newEnrollments;
    }

    public Enrollment setEnrollment(Enrollment enrollment) {


        // 1. Vérifier Student
        Student student;
        try {
            student = studentFeign.getStudent(enrollment.getStudentId());
        } catch (Exception e) {
            throw new RuntimeException("Student not found with id " + enrollment.getStudentId());
        }

        // 2. Vérifier Course
        Course course;
        try {
            course = courseFeign.getCourse(enrollment.getCourseId());
        } catch (Exception e) {
            throw new RuntimeException("Course not found with id " + enrollment.getCourseId());
        }
        // 4. Sauvegarde
        return enrollmentRepository.save(enrollment);
    }
}