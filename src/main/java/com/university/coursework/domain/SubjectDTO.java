package com.university.coursework.domain;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class SubjectDTO {
    UUID id;
    String name;
    int semester;
    int credits;
    String teacherName;
}
