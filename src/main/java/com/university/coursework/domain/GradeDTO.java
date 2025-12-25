package com.university.coursework.domain;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class GradeDTO {
    UUID id;
    UUID studentId;
    UUID subjectId;
    int gradeValue;
    String ectsGrade;
    LocalDate gradedAt;
    String comment;
}
