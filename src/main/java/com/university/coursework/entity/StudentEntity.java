package com.university.coursework.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Entity
@Table(name = "students")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class StudentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "student_group", nullable = false, length = 50)
    private String studentGroup;

    @Column(name = "record_book_number", nullable = false, length = 50, unique = true)
    private String recordBookNumber;
}
