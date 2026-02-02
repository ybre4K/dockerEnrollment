package com.example.msstudent.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Student {
        @Id @GeneratedValue(strategy= GenerationType.IDENTITY)
        private long id ;
        private String name;
        private String email;
}
