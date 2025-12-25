package com.university.coursework.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Entity
@Table(name = "subjects")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class SubjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false)
    private int semester;

    @Column(nullable = false)
    private int credits;

    @Column(name = "teacher_name", length = 200)
    private String teacherName;
}
