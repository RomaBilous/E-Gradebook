package com.university.coursework.domain;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class StudentDTO {
    UUID id;
    UUID userId;
    String fullName;
    String studentGroup;
    String recordBookNumber;
}
