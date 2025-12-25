package com.university.coursework.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.university.coursework.domain.StudentDTO;
import com.university.coursework.domain.enums.Role;
import com.university.coursework.entity.StudentEntity;
import com.university.coursework.entity.UserEntity;
import com.university.coursework.exception.StudentNotFoundException;
import com.university.coursework.exception.UserNotFoundException;
import com.university.coursework.repository.StudentRepository;
import com.university.coursework.repository.UserRepository;
import com.university.coursework.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserRepository userRepository;

    private StudentServiceImpl studentService;

    private UUID userId;
    private UUID studentId;

    private UserEntity userEntity;
    private StudentEntity studentEntity;
    private StudentDTO studentDTO;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(studentRepository, userRepository);

        userId = UUID.randomUUID();
        studentId = UUID.randomUUID();

        userEntity = UserEntity.builder()
                .id(userId)
                .email("student_user@example.com")
                .password("securepassword")
                .role(Role.ADMIN)
                .build();

        studentEntity = StudentEntity.builder()
                .id(studentId)
                .user(userEntity)
                .fullName("Test Student")
                .studentGroup("PD-34")
                .recordBookNumber("RB-0001")
                .build();

        studentDTO = StudentDTO.builder()
                .id(studentId)
                .userId(userId)
                .fullName("Test Student")
                .studentGroup("PD-34")
                .recordBookNumber("RB-0001")
                .build();
    }

    @Test
    void testFindAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(studentEntity));

        List<StudentDTO> result = studentService.findAllStudents();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Student", result.get(0).getFullName());
        verify(studentRepository).findAll();
    }

    @Test
    void testFindStudentById() {
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(studentEntity));

        StudentDTO result = studentService.findStudentById(studentId);

        assertNotNull(result);
        assertEquals(studentId, result.getId());
        assertEquals("RB-0001", result.getRecordBookNumber());
        verify(studentRepository).findById(studentId);
    }

    @Test
    void testFindStudentByIdNotFound() {
        when(studentRepository.findById(studentId)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> studentService.findStudentById(studentId));
    }

    @Test
    void testCreateStudent() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(studentRepository.save(any(StudentEntity.class))).thenReturn(studentEntity);

        StudentDTO result = studentService.createStudent(studentDTO);

        assertNotNull(result);
        assertEquals("PD-34", result.getStudentGroup());
        verify(studentRepository).save(any(StudentEntity.class));
    }

    @Test
    void testCreateStudentUserNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> studentService.createStudent(studentDTO));
    }

    @Test
    void testUpdateStudent() {
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(studentEntity));
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(studentRepository.save(any(StudentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentDTO updatedDTO = StudentDTO.builder()
                .userId(userId)
                .fullName("Updated Student")
                .studentGroup("PD-35")
                .recordBookNumber("RB-0001")
                .build();

        StudentDTO result = studentService.updateStudent(studentId, updatedDTO);

        assertNotNull(result);
        assertEquals("Updated Student", result.getFullName());
        assertEquals("PD-35", result.getStudentGroup());
        verify(studentRepository).save(any(StudentEntity.class));
    }

    @Test
    void testDeleteStudent() {
        when(studentRepository.existsById(studentId)).thenReturn(true);

        studentService.deleteStudent(studentId);

        verify(studentRepository).deleteById(studentId);
    }

    @Test
    void testDeleteStudentNotFound() {
        when(studentRepository.existsById(studentId)).thenReturn(false);
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(studentId));
    }
}
