package com.university.coursework.service.impl;

import com.university.coursework.domain.StudentDTO;
import com.university.coursework.entity.StudentEntity;
import com.university.coursework.entity.UserEntity;
import com.university.coursework.exception.StudentNotFoundException;
import com.university.coursework.exception.UserNotFoundException;
import com.university.coursework.repository.StudentRepository;
import com.university.coursework.repository.UserRepository;
import com.university.coursework.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    public List<StudentDTO> findAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StudentDTO createStudent(StudentDTO studentDTO) {
        StudentEntity student = mapToEntity(studentDTO);
        return mapToDTO(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO findStudentById(UUID id) {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
        return mapToDTO(student);
    }

    @Override
    @Transactional
    public StudentDTO updateStudent(UUID id, StudentDTO studentDTO) {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        UserEntity user = userRepository.findById(studentDTO.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + studentDTO.getUserId()));

        student = student.toBuilder()
                .user(user)
                .fullName(studentDTO.getFullName())
                .studentGroup(studentDTO.getStudentGroup())
                .recordBookNumber(studentDTO.getRecordBookNumber())
                .build();

        return mapToDTO(studentRepository.save(student));
    }

    @Override
    @Transactional
    public void deleteStudent(UUID id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    private StudentDTO mapToDTO(StudentEntity student) {
        return StudentDTO.builder()
                .id(student.getId())
                .userId(student.getUser() != null ? student.getUser().getId() : null)
                .fullName(student.getFullName())
                .studentGroup(student.getStudentGroup())
                .recordBookNumber(student.getRecordBookNumber())
                .build();
    }

    private StudentEntity mapToEntity(StudentDTO studentDTO) {
        UserEntity user = userRepository.findById(studentDTO.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + studentDTO.getUserId()));

        return StudentEntity.builder()
                .user(user)
                .fullName(studentDTO.getFullName())
                .studentGroup(studentDTO.getStudentGroup())
                .recordBookNumber(studentDTO.getRecordBookNumber())
                .build();
    }
}
