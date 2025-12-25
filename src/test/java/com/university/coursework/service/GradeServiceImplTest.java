package com.university.coursework.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.university.coursework.domain.GradeDTO;
import com.university.coursework.domain.enums.Role;
import com.university.coursework.entity.GradeEntity;
import com.university.coursework.entity.StudentEntity;
import com.university.coursework.entity.SubjectEntity;
import com.university.coursework.entity.UserEntity;
import com.university.coursework.exception.GradeNotFoundException;
import com.university.coursework.exception.StudentNotFoundException;
import com.university.coursework.exception.SubjectNotFoundException;
import com.university.coursework.repository.GradeRepository;
import com.university.coursework.repository.StudentRepository;
import com.university.coursework.repository.SubjectRepository;
import com.university.coursework.service.impl.GradeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class GradeServiceImplTest {

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SubjectRepository subjectRepository;

    private GradeServiceImpl gradeService;

    private UUID userId;
    private UUID studentId;
    private UUID subjectId;
    private UUID gradeId;

    private UserEntity userEntity;
    private StudentEntity studentEntity;
    private SubjectEntity subjectEntity;
    private GradeEntity gradeEntity;
    private GradeDTO gradeDTO;

    @BeforeEach
    void setUp() {
        gradeService = new GradeServiceImpl(gradeRepository, studentRepository, subjectRepository);

        userId = UUID.randomUUID();
        studentId = UUID.randomUUID();
        subjectId = UUID.randomUUID();
        gradeId = UUID.randomUUID();

        userEntity = UserEntity.builder()
                .id(userId)
                .email("test_admin@example.com")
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

        subjectEntity = SubjectEntity.builder()
                .id(subjectId)
                .name("Java Programming")
                .semester(3)
                .credits(5)
                .teacherName("Ivan Ivanov")
                .build();

        gradeEntity = GradeEntity.builder()
                .id(gradeId)
                .student(studentEntity)
                .subject(subjectEntity)
                .gradeValue(95)
                .ectsGrade("A")
                .gradedAt(LocalDate.now())
                .comment("Excellent work")
                .build();

        gradeDTO = GradeDTO.builder()
                .id(gradeId)
                .studentId(studentId)
                .subjectId(subjectId)
                .gradeValue(95)
                .ectsGrade("A")
                .gradedAt(LocalDate.now())
                .comment("Excellent work")
                .build();
    }

    @Test
    void testFindAllGrades() {
        when(gradeRepository.findAll()).thenReturn(List.of(gradeEntity));

        List<GradeDTO> result = gradeService.findAllGrades();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(95, result.get(0).getGradeValue());
        verify(gradeRepository).findAll();
    }

    @Test
    void testFindGradeById() {
        when(gradeRepository.findById(gradeId)).thenReturn(Optional.of(gradeEntity));

        GradeDTO result = gradeService.findGradeById(gradeId);

        assertNotNull(result);
        assertEquals(gradeId, result.getId());
        assertEquals("A", result.getEctsGrade());
        verify(gradeRepository).findById(gradeId);
    }

    @Test
    void testFindGradeByIdNotFound() {
        when(gradeRepository.findById(gradeId)).thenReturn(Optional.empty());
        assertThrows(GradeNotFoundException.class, () -> gradeService.findGradeById(gradeId));
    }

    @Test
    void testCreateGrade() {
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(studentEntity));
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subjectEntity));
        when(gradeRepository.save(any(GradeEntity.class))).thenReturn(gradeEntity);

        GradeDTO result = gradeService.createGrade(gradeDTO);

        assertNotNull(result);
        assertEquals(95, result.getGradeValue());
        verify(gradeRepository).save(any(GradeEntity.class));
    }

    @Test
    void testCreateGradeSubjectNotFound() {
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(studentEntity));
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.empty());

        assertThrows(SubjectNotFoundException.class, () -> gradeService.createGrade(gradeDTO));
    }

    @Test
    void testUpdateGrade() {
        when(gradeRepository.findById(gradeId)).thenReturn(Optional.of(gradeEntity));
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(studentEntity));
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subjectEntity));
        when(gradeRepository.save(any(GradeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GradeDTO updatedDTO = GradeDTO.builder()
                .studentId(studentId)
                .subjectId(subjectId)
                .gradeValue(77)
                .ectsGrade("C")
                .gradedAt(LocalDate.now())
                .comment("Updated comment")
                .build();

        GradeDTO result = gradeService.updateGrade(gradeId, updatedDTO);

        assertNotNull(result);
        assertEquals(77, result.getGradeValue());
        assertEquals("C", result.getEctsGrade());
        verify(gradeRepository).save(any(GradeEntity.class));
    }

    @Test
    void testDeleteGrade() {
        when(gradeRepository.existsById(gradeId)).thenReturn(true);

        gradeService.deleteGrade(gradeId);

        verify(gradeRepository).deleteById(gradeId);
    }

    @Test
    void testDeleteGradeNotFound() {
        when(gradeRepository.existsById(gradeId)).thenReturn(false);
        assertThrows(GradeNotFoundException.class, () -> gradeService.deleteGrade(gradeId));
    }
}
