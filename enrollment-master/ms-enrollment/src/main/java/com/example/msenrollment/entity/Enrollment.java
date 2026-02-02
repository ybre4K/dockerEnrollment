package com.example.msenrollment.entity;

import com.example.msenrollment.modele.Course;
import com.example.msenrollment.modele.Student;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Enrollment {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime enrollmentDate;
    @PrePersist
    public void onCreate() {
        this.enrollmentDate = LocalDateTime.now();
    }

    @Column(name="student_id",nullable = false)
    private Long studentId;

    @Column(name="course_id",nullable = false)
    private Long courseId;

    @Transient
    private Student student;

    @Transient
    private Course course;
}
