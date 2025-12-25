package com.university.coursework.service;

import com.university.coursework.domain.GradeDTO;
import com.university.coursework.exception.GradeNotFoundException;

import java.util.List;
import java.util.UUID;

public interface GradeService {
    List<GradeDTO> findAllGrades();
    GradeDTO createGrade(GradeDTO gradeDTO);
    GradeDTO findGradeById(UUID id) throws GradeNotFoundException;
    GradeDTO updateGrade(UUID id, GradeDTO gradeDTO) throws GradeNotFoundException;
    void deleteGrade(UUID id) throws GradeNotFoundException;
}
