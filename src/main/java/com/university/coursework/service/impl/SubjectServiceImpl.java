package com.university.coursework.service.impl;

import com.university.coursework.domain.SubjectDTO;
import com.university.coursework.entity.SubjectEntity;
import com.university.coursework.exception.SubjectNotFoundException;
import com.university.coursework.repository.SubjectRepository;
import com.university.coursework.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;

    @Override
    public List<SubjectDTO> findAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SubjectDTO createSubject(SubjectDTO subjectDTO) {
        SubjectEntity subject = mapToEntity(subjectDTO);
        return mapToDTO(subjectRepository.save(subject));
    }

    @Override
    @Transactional(readOnly = true)
    public SubjectDTO findSubjectById(UUID id) {
        SubjectEntity subject = subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException("Subject not found with id: " + id));
        return mapToDTO(subject);
    }

    @Override
    @Transactional
    public SubjectDTO updateSubject(UUID id, SubjectDTO subjectDTO) {
        SubjectEntity subject = subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException("Subject not found with id: " + id));

        subject = subject.toBuilder()
                .name(subjectDTO.getName())
                .semester(subjectDTO.getSemester())
                .credits(subjectDTO.getCredits())
                .teacherName(subjectDTO.getTeacherName())
                .build();

        return mapToDTO(subjectRepository.save(subject));
    }

    @Override
    @Transactional
    public void deleteSubject(UUID id) {
        if (!subjectRepository.existsById(id)) {
            throw new SubjectNotFoundException("Subject not found with id: " + id);
        }
        subjectRepository.deleteById(id);
    }

    private SubjectDTO mapToDTO(SubjectEntity subject) {
        return SubjectDTO.builder()
                .id(subject.getId())
                .name(subject.getName())
                .semester(subject.getSemester())
                .credits(subject.getCredits())
                .teacherName(subject.getTeacherName())
                .build();
    }

    private SubjectEntity mapToEntity(SubjectDTO subjectDTO) {
        return SubjectEntity.builder()
                .name(subjectDTO.getName())
                .semester(subjectDTO.getSemester())
                .credits(subjectDTO.getCredits())
                .teacherName(subjectDTO.getTeacherName())
                .build();
    }
}
