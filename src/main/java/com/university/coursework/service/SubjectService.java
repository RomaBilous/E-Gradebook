package com.university.coursework.service;

import com.university.coursework.domain.SubjectDTO;
import com.university.coursework.exception.SubjectNotFoundException;

import java.util.List;
import java.util.UUID;

public interface SubjectService {
    List<SubjectDTO> findAllSubjects();
    SubjectDTO createSubject(SubjectDTO subjectDTO);
    SubjectDTO findSubjectById(UUID id) throws SubjectNotFoundException;
    SubjectDTO updateSubject(UUID id, SubjectDTO subjectDTO) throws SubjectNotFoundException;
    void deleteSubject(UUID id) throws SubjectNotFoundException;
}
