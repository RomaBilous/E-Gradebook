package com.university.coursework.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Entity
@Table(name = "grades")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class GradeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentEntity student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private SubjectEntity subject;

    @Column(name = "grade_value", nullable = false)
    private int gradeValue;

    @Column(name = "ects_grade", length = 5)
    private String ectsGrade;

    @Column(name = "graded_at", nullable = false)
    private LocalDate gradedAt;

    @Column(length = 500)
    private String comment;
}
