package com.university.coursework.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.university.coursework.domain.SubjectDTO;
import com.university.coursework.entity.SubjectEntity;
import com.university.coursework.exception.SubjectNotFoundException;
import com.university.coursework.repository.SubjectRepository;
import com.university.coursework.service.impl.SubjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class SubjectServiceImplTest {

    @Mock
    private SubjectRepository subjectRepository;

    private SubjectServiceImpl subjectService;

    private UUID subjectId;
    private SubjectEntity subjectEntity;
    private SubjectDTO subjectDTO;

    @BeforeEach
    void setUp() {
        subjectService = new SubjectServiceImpl(subjectRepository);
        subjectId = UUID.randomUUID();

        subjectEntity = SubjectEntity.builder()
                .id(subjectId)
                .name("Java Programming")
                .semester(3)
                .credits(5)
                .teacherName("Ivan Ivanov")
                .build();

        subjectDTO = SubjectDTO.builder()
                .id(subjectId)
                .name("Java Programming")
                .semester(3)
                .credits(5)
                .teacherName("Ivan Ivanov")
                .build();
    }

    @Test
    void testFindAllSubjects() {
        when(subjectRepository.findAll()).thenReturn(List.of(subjectEntity));

        List<SubjectDTO> result = subjectService.findAllSubjects();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Java Programming", result.get(0).getName());
        verify(subjectRepository).findAll();
    }

    @Test
    void testFindSubjectById() {
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subjectEntity));

        SubjectDTO result = subjectService.findSubjectById(subjectId);

        assertNotNull(result);
        assertEquals(subjectId, result.getId());
        assertEquals(5, result.getCredits());
        verify(subjectRepository).findById(subjectId);
    }

    @Test
    void testFindSubjectByIdNotFound() {
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.empty());
        assertThrows(SubjectNotFoundException.class, () -> subjectService.findSubjectById(subjectId));
    }

    @Test
    void testCreateSubject() {
        when(subjectRepository.save(any(SubjectEntity.class))).thenReturn(subjectEntity);

        SubjectDTO result = subjectService.createSubject(subjectDTO);

        assertNotNull(result);
        assertEquals("Ivan Ivanov", result.getTeacherName());
        verify(subjectRepository).save(any(SubjectEntity.class));
    }

    @Test
    void testUpdateSubject() {
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subjectEntity));
        when(subjectRepository.save(any(SubjectEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubjectDTO updatedDTO = SubjectDTO.builder()
                .name("Advanced Java")
                .semester(4)
                .credits(6)
                .teacherName("Petro Petrenko")
                .build();

        SubjectDTO result = subjectService.updateSubject(subjectId, updatedDTO);

        assertNotNull(result);
        assertEquals("Advanced Java", result.getName());
        assertEquals(4, result.getSemester());
        verify(subjectRepository).save(any(SubjectEntity.class));
    }

    @Test
    void testDeleteSubject() {
        when(subjectRepository.existsById(subjectId)).thenReturn(true);

        subjectService.deleteSubject(subjectId);

        verify(subjectRepository).deleteById(subjectId);
    }

    @Test
    void testDeleteSubjectNotFound() {
        when(subjectRepository.existsById(subjectId)).thenReturn(false);
        assertThrows(SubjectNotFoundException.class, () -> subjectService.deleteSubject(subjectId));
    }
}
