package com.university.coursework.IntegrationTests;

import com.university.coursework.config.TestDataSetup;
import com.university.coursework.domain.SubjectDTO;
import com.university.coursework.repository.GradeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SubjectInfoIT {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private TestDataSetup testDataSetup;

    @Autowired
    private GradeRepository gradeRepository;

    private UUID subjectId;
    private String userToken;

    @BeforeEach
    void setup() {
        TestDataSetup.TestData testData = testDataSetup.setupTestData();
        subjectId = testData.subjectId();
        userToken = testData.userToken();
    }

    @Test
    void shouldRetrieveAllSubjects() {
        webTestClient.get()
                .uri("/api/v1/subjects")
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(SubjectDTO.class)
                .consumeWith(response -> {
                    List<SubjectDTO> subjects = response.getResponseBody();
                    assertNotNull(subjects);
                    assertFalse(subjects.isEmpty());
                });
    }

    @Test
    void shouldRetrieveSubjectById() {
        webTestClient.get()
                .uri("/api/v1/subjects/{subjectId}", subjectId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SubjectDTO.class)
                .consumeWith(response -> {
                    SubjectDTO subject = response.getResponseBody();
                    assertNotNull(subject);
                    assertEquals("Java Programming", subject.getName());
                    assertEquals(3, subject.getSemester());
                });
    }

    @Test
    void shouldCreateNewSubject() {
        SubjectDTO newSubject = SubjectDTO.builder()
                .name("Databases")
                .semester(2)
                .credits(4)
                .teacherName("Petro Petrenko")
                .build();

        webTestClient.post()
                .uri("/api/v1/subjects")
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(newSubject)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SubjectDTO.class)
                .consumeWith(response -> {
                    SubjectDTO created = response.getResponseBody();
                    assertNotNull(created);
                    assertEquals("Databases", created.getName());
                });
    }

    @Test
    void shouldUpdateSubject() {
        SubjectDTO updated = SubjectDTO.builder()
                .name("Advanced Java")
                .semester(3)
                .credits(6)
                .teacherName("Ivan Ivanov")
                .build();

        webTestClient.put()
                .uri("/api/v1/subjects/{subjectId}", subjectId)
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(updated)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SubjectDTO.class)
                .consumeWith(response -> {
                    SubjectDTO subject = response.getResponseBody();
                    assertNotNull(subject);
                    assertEquals("Advanced Java", subject.getName());
                });
    }

    @Test
    void shouldDeleteSubject() {
        // grades мають FK на subject -> чистимо grades перед delete
        gradeRepository.deleteAll();

        webTestClient.delete()
                .uri("/api/v1/subjects/{subjectId}", subjectId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void shouldReturnNotFoundForNonexistentSubject() {
        UUID nonexistentSubjectId = UUID.randomUUID();

        webTestClient.get()
                .uri("/api/v1/subjects/{subjectId}", nonexistentSubjectId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Subject not found with id: " + nonexistentSubjectId);
    }

    @Test
    void shouldReturnNotFoundForUpdatingNonexistentSubject() {
        UUID nonexistentSubjectId = UUID.randomUUID();

        SubjectDTO updated = SubjectDTO.builder()
                .name("Ghost Subject")
                .semester(9)
                .credits(1)
                .teacherName("Nobody")
                .build();

        webTestClient.put()
                .uri("/api/v1/subjects/{subjectId}", nonexistentSubjectId)
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(updated)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Subject not found with id: " + nonexistentSubjectId);
    }

    @Test
    void shouldReturnNotFoundForDeletingNonexistentSubject() {
        UUID nonexistentSubjectId = UUID.randomUUID();

        webTestClient.delete()
                .uri("/api/v1/subjects/{subjectId}", nonexistentSubjectId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Subject not found with id: " + nonexistentSubjectId);
    }
}
