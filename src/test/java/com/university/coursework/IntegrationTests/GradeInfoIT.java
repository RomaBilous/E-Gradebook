package com.university.coursework.IntegrationTests;

import com.university.coursework.config.TestDataSetup;
import com.university.coursework.domain.GradeDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GradeInfoIT {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private TestDataSetup testDataSetup;

    private UUID studentId;
    private UUID subjectId;
    private UUID gradeId;
    private String userToken;

    @BeforeEach
    void setup() {
        TestDataSetup.TestData testData = testDataSetup.setupTestData();
        studentId = testData.studentId();
        subjectId = testData.subjectId();
        gradeId = testData.gradeId();
        userToken = testData.userToken();
    }

    @Test
    void shouldRetrieveAllGrades() {
        webTestClient.get()
                .uri("/api/v1/grades")
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(GradeDTO.class)
                .consumeWith(response -> {
                    List<GradeDTO> grades = response.getResponseBody();
                    assertNotNull(grades);
                    assertFalse(grades.isEmpty());
                });
    }

    @Test
    void shouldRetrieveGradeById() {
        webTestClient.get()
                .uri("/api/v1/grades/{gradeId}", gradeId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody(GradeDTO.class)
                .consumeWith(response -> {
                    GradeDTO grade = response.getResponseBody();
                    assertNotNull(grade);
                    assertEquals(95, grade.getGradeValue());
                    assertEquals("A", grade.getEctsGrade());
                });
    }

    @Test
    void shouldCreateNewGrade() {
        GradeDTO newGrade = GradeDTO.builder()
                .studentId(studentId)
                .subjectId(subjectId)
                .gradeValue(88)
                .ectsGrade("B")
                .gradedAt(LocalDate.now())
                .comment("Good result")
                .build();

        webTestClient.post()
                .uri("/api/v1/grades")
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(newGrade)
                .exchange()
                .expectStatus().isOk()
                .expectBody(GradeDTO.class)
                .consumeWith(response -> {
                    GradeDTO created = response.getResponseBody();
                    assertNotNull(created);
                    assertEquals(88, created.getGradeValue());
                    assertEquals("B", created.getEctsGrade());
                });
    }

    @Test
    void shouldUpdateGrade() {
        GradeDTO updated = GradeDTO.builder()
                .studentId(studentId)
                .subjectId(subjectId)
                .gradeValue(77)
                .ectsGrade("C")
                .gradedAt(LocalDate.now())
                .comment("Updated comment")
                .build();

        webTestClient.put()
                .uri("/api/v1/grades/{gradeId}", gradeId)
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(updated)
                .exchange()
                .expectStatus().isOk()
                .expectBody(GradeDTO.class)
                .consumeWith(response -> {
                    GradeDTO grade = response.getResponseBody();
                    assertNotNull(grade);
                    assertEquals(77, grade.getGradeValue());
                    assertEquals("C", grade.getEctsGrade());
                });
    }

    @Test
    void shouldDeleteGrade() {
        webTestClient.delete()
                .uri("/api/v1/grades/{gradeId}", gradeId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void shouldReturnNotFoundForNonexistentGrade() {
        UUID nonexistentGradeId = UUID.randomUUID();

        webTestClient.get()
                .uri("/api/v1/grades/{gradeId}", nonexistentGradeId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Grade not found with id: " + nonexistentGradeId);
    }

    @Test
    void shouldReturnNotFoundForUpdatingNonexistentGrade() {
        UUID nonexistentGradeId = UUID.randomUUID();

        GradeDTO updated = GradeDTO.builder()
                .studentId(studentId)
                .subjectId(subjectId)
                .gradeValue(60)
                .ectsGrade("E")
                .gradedAt(LocalDate.now())
                .comment("Should not update")
                .build();

        webTestClient.put()
                .uri("/api/v1/grades/{gradeId}", nonexistentGradeId)
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(updated)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Grade not found with id: " + nonexistentGradeId);
    }

    @Test
    void shouldReturnNotFoundForDeletingNonexistentGrade() {
        UUID nonexistentGradeId = UUID.randomUUID();

        webTestClient.delete()
                .uri("/api/v1/grades/{gradeId}", nonexistentGradeId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Grade not found with id: " + nonexistentGradeId);
    }
}
