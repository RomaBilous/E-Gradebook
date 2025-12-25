package com.university.coursework.service.impl;

import com.university.coursework.domain.GradeDTO;
import com.university.coursework.entity.GradeEntity;
import com.university.coursework.entity.StudentEntity;
import com.university.coursework.entity.SubjectEntity;
import com.university.coursework.exception.GradeNotFoundException;
import com.university.coursework.exception.StudentNotFoundException;
import com.university.coursework.exception.SubjectNotFoundException;
import com.university.coursework.repository.GradeRepository;
import com.university.coursework.repository.StudentRepository;
import com.university.coursework.repository.SubjectRepository;
import com.university.coursework.service.GradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GradeServiceImpl implements GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    @Override
    public List<GradeDTO> findAllGrades() {
        return gradeRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GradeDTO createGrade(GradeDTO gradeDTO) {
        GradeEntity grade = mapToEntity(gradeDTO);
        return mapToDTO(gradeRepository.save(grade));
    }

    @Override
    @Transactional(readOnly = true)
    public GradeDTO findGradeById(UUID id) {
        GradeEntity grade = gradeRepository.findById(id)
                .orElseThrow(() -> new GradeNotFoundException("Grade not found with id: " + id));
        return mapToDTO(grade);
    }

    @Override
    @Transactional
    public GradeDTO updateGrade(UUID id, GradeDTO gradeDTO) {
        GradeEntity grade = gradeRepository.findById(id)
                .orElseThrow(() -> new GradeNotFoundException("Grade not found with id: " + id));

        StudentEntity student = studentRepository.findById(gradeDTO.getStudentId())
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + gradeDTO.getStudentId()));

        SubjectEntity subject = subjectRepository.findById(gradeDTO.getSubjectId())
                .orElseThrow(() -> new SubjectNotFoundException("Subject not found with id: " + gradeDTO.getSubjectId()));

        grade = grade.toBuilder()
                .student(student)
                .subject(subject)
                .gradeValue(gradeDTO.getGradeValue())
                .ectsGrade(gradeDTO.getEctsGrade())
                .gradedAt(gradeDTO.getGradedAt())
                .comment(gradeDTO.getComment())
                .build();

        return mapToDTO(gradeRepository.save(grade));
    }

    @Override
    @Transactional
    public void deleteGrade(UUID id) {
        if (!gradeRepository.existsById(id)) {
            throw new GradeNotFoundException("Grade not found with id: " + id);
        }
        gradeRepository.deleteById(id);
    }

    private GradeDTO mapToDTO(GradeEntity grade) {
        return GradeDTO.builder()
                .id(grade.getId())
                .studentId(grade.getStudent() != null ? grade.getStudent().getId() : null)
                .subjectId(grade.getSubject() != null ? grade.getSubject().getId() : null)
                .gradeValue(grade.getGradeValue())
                .ectsGrade(grade.getEctsGrade())
                .gradedAt(grade.getGradedAt())
                .comment(grade.getComment())
                .build();
    }

    private GradeEntity mapToEntity(GradeDTO gradeDTO) {
        StudentEntity student = studentRepository.findById(gradeDTO.getStudentId())
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + gradeDTO.getStudentId()));

        SubjectEntity subject = subjectRepository.findById(gradeDTO.getSubjectId())
                .orElseThrow(() -> new SubjectNotFoundException("Subject not found with id: " + gradeDTO.getSubjectId()));

        return GradeEntity.builder()
                .student(student)
                .subject(subject)
                .gradeValue(gradeDTO.getGradeValue())
                .ectsGrade(gradeDTO.getEctsGrade())
                .gradedAt(gradeDTO.getGradedAt())
                .comment(gradeDTO.getComment())
                .build();
    }
}
