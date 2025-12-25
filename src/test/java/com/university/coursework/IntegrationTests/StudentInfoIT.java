package com.university.coursework.IntegrationTests;

import com.university.coursework.config.TestDataSetup;
import com.university.coursework.domain.StudentDTO;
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
public class StudentInfoIT {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private TestDataSetup testDataSetup;

    @Autowired
    private GradeRepository gradeRepository;

    private UUID userId;
    private UUID studentId;
    private String userToken;

    @BeforeEach
    void setup() {
        TestDataSetup.TestData testData = testDataSetup.setupTestData();
        userId = testData.userId();
        studentId = testData.studentId();
        userToken = testData.userToken();
    }

    @Test
    void shouldRetrieveAllStudents() {
        webTestClient.get()
                .uri("/api/v1/students")
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(StudentDTO.class)
                .consumeWith(response -> {
                    List<StudentDTO> students = response.getResponseBody();
                    assertNotNull(students);
                    assertFalse(students.isEmpty());
                });
    }

    @Test
    void shouldRetrieveStudentById() {
        webTestClient.get()
                .uri("/api/v1/students/{studentId}", studentId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody(StudentDTO.class)
                .consumeWith(response -> {
                    StudentDTO student = response.getResponseBody();
                    assertNotNull(student);
                    assertEquals("Test Student", student.getFullName());
                    assertEquals("PD-34", student.getStudentGroup());
                });
    }

    @Test
    void shouldCreateNewStudent() {
        StudentDTO newStudent = StudentDTO.builder()
                .userId(userId)
                .fullName("New Student")
                .studentGroup("PD-35")
                .recordBookNumber("RB-0002")
                .build();

        webTestClient.post()
                .uri("/api/v1/students")
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(newStudent)
                .exchange()
                .expectStatus().isOk()
                .expectBody(StudentDTO.class)
                .consumeWith(response -> {
                    StudentDTO created = response.getResponseBody();
                    assertNotNull(created);
                    assertEquals("New Student", created.getFullName());
                    assertEquals("RB-0002", created.getRecordBookNumber());
                });
    }

    @Test
    void shouldUpdateStudent() {
        StudentDTO updatedStudent = StudentDTO.builder()
                .userId(userId)
                .fullName("Updated Student")
                .studentGroup("PD-34")
                .recordBookNumber("RB-0001")
                .build();

        webTestClient.put()
                .uri("/api/v1/students/{studentId}", studentId)
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(updatedStudent)
                .exchange()
                .expectStatus().isOk()
                .expectBody(StudentDTO.class)
                .consumeWith(response -> {
                    StudentDTO student = response.getResponseBody();
                    assertNotNull(student);
                    assertEquals("Updated Student", student.getFullName());
                });
    }

    @Test
    void shouldDeleteStudent() {
        // grades мають FK на student -> щоб не впасти на delete, чистимо grades
        gradeRepository.deleteAll();

        webTestClient.delete()
                .uri("/api/v1/students/{studentId}", studentId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void shouldReturnNotFoundForNonexistentStudent() {
        UUID nonexistentStudentId = UUID.randomUUID();

        webTestClient.get()
                .uri("/api/v1/students/{studentId}", nonexistentStudentId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Student not found with id: " + nonexistentStudentId);
    }

    @Test
    void shouldReturnNotFoundForUpdatingNonexistentStudent() {
        UUID nonexistentStudentId = UUID.randomUUID();

        StudentDTO updatedStudent = StudentDTO.builder()
                .userId(userId)
                .fullName("Ghost Student")
                .studentGroup("PD-99")
                .recordBookNumber("RB-9999")
                .build();

        webTestClient.put()
                .uri("/api/v1/students/{studentId}", nonexistentStudentId)
                .header("Authorization", "Bearer " + userToken)
                .bodyValue(updatedStudent)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Student not found with id: " + nonexistentStudentId);
    }

    @Test
    void shouldReturnNotFoundForDeletingNonexistentStudent() {
        UUID nonexistentStudentId = UUID.randomUUID();

        webTestClient.delete()
                .uri("/api/v1/students/{studentId}", nonexistentStudentId)
                .header("Authorization", "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Student not found with id: " + nonexistentStudentId);
    }
}
