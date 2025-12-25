package com.university.coursework.service;

import com.university.coursework.domain.StudentDTO;
import com.university.coursework.exception.StudentNotFoundException;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    List<StudentDTO> findAllStudents();
    StudentDTO createStudent(StudentDTO studentDTO);
    StudentDTO findStudentById(UUID id) throws StudentNotFoundException;
    StudentDTO updateStudent(UUID id, StudentDTO studentDTO) throws StudentNotFoundException;
    void deleteStudent(UUID id) throws StudentNotFoundException;
}
