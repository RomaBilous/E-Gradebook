package com.university.coursework.controller;

import com.university.coursework.domain.SubjectDTO;
import com.university.coursework.exception.SubjectNotFoundException;
import com.university.coursework.service.SubjectService;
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
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
@Tag(name = "Subjects", description = "APIs for managing subjects")
public class SubjectController {

    private final SubjectService subjectService;

    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Get all subjects", description = "Retrieves a list of all subjects.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subjects retrieved successfully")
    })
    public ResponseEntity<List<SubjectDTO>> getAllSubjects() {
        return ResponseEntity.ok(subjectService.findAllSubjects());
    }

    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Create a new subject", description = "Creates a new subject.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Subject created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid subject data")
    })
    public ResponseEntity<SubjectDTO> createSubject(@Valid @RequestBody SubjectDTO subjectDTO) {
        return ResponseEntity.ok(subjectService.createSubject(subjectDTO));
    }

    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Get subject by ID", description = "Retrieves subject details by ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subject retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Subject not found")
    })
    public ResponseEntity<SubjectDTO> getSubjectById(@Parameter(description = "Subject ID") @PathVariable UUID id) throws SubjectNotFoundException {
        return ResponseEntity.ok(subjectService.findSubjectById(id));
    }

    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Update subject", description = "Updates an existing subject.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subject updated successfully"),
            @ApiResponse(responseCode = "404", description = "Subject not found")
    })
    public ResponseEntity<SubjectDTO> updateSubject(@Parameter(description = "Subject ID") @PathVariable UUID id,
                                                    @Valid @RequestBody SubjectDTO subjectDTO) throws SubjectNotFoundException {
        return ResponseEntity.ok(subjectService.updateSubject(id, subjectDTO));
    }

    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete subject", description = "Deletes a subject.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Subject deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Subject not found")
    })
    public ResponseEntity<Void> deleteSubject(@Parameter(description = "Subject ID") @PathVariable UUID id) throws SubjectNotFoundException {
        subjectService.deleteSubject(id);
        return ResponseEntity.noContent().build();
    }
}
