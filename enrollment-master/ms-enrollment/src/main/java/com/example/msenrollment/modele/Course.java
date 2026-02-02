package com.example.msenrollment.modele;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    private long id ;
    private String name;
    private String description;
}
