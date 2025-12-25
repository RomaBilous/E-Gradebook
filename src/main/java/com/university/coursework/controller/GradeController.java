package com.university.coursework.controller;

import com.university.coursework.domain.GradeDTO;
import com.university.coursework.exception.GradeNotFoundException;
import com.university.coursework.service.GradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor
@Tag(name = "Grades", description = "APIs for managing grades in electronic gradebook")
public class GradeController {

    private final GradeService gradeService;

    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Get all grades", description = "Retrieves a list of all grades.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grades retrieved successfully")
    })
    public ResponseEntity<List<GradeDTO>> getAllGrades() {
        return ResponseEntity.ok(gradeService.findAllGrades());
    }

    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Create a new grade", description = "Adds a new grade record for a student and subject.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Grade created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid grade data")
    })
    public ResponseEntity<GradeDTO> createGrade(@Valid @RequestBody GradeDTO gradeDTO) {
        return ResponseEntity.ok(gradeService.createGrade(gradeDTO));
    }

    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Get grade by ID", description = "Retrieves grade details by ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grade retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<GradeDTO> getGradeById(@Parameter(description = "Grade ID") @PathVariable UUID id) throws GradeNotFoundException {
        return ResponseEntity.ok(gradeService.findGradeById(id));
    }

    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Update grade", description = "Updates an existing grade record.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grade updated successfully"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<GradeDTO> updateGrade(@Parameter(description = "Grade ID") @PathVariable UUID id,
                                                @Valid @RequestBody GradeDTO gradeDTO) throws GradeNotFoundException {
        return ResponseEntity.ok(gradeService.updateGrade(id, gradeDTO));
    }

    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete grade", description = "Deletes a grade record.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Grade deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<Void> deleteGrade(@Parameter(description = "Grade ID") @PathVariable UUID id) throws GradeNotFoundException {
        gradeService.deleteGrade(id);
        return ResponseEntity.noContent().build();
    }
}
