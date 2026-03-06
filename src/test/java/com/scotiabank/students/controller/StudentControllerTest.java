package com.scotiabank.students.controller;

import com.scotiabank.students.dto.request.StudentRequestDto;
import com.scotiabank.students.dto.response.ApiResponse;
import com.scotiabank.students.dto.response.StudentResponseDto;
import com.scotiabank.students.dto.response.StudentSummary;
import com.scotiabank.students.exception.DuplicateStudentException;
import com.scotiabank.students.exception.StudentNotFoundException;
import com.scotiabank.students.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@WebFluxTest(StudentController.class)
@DisplayName("StudentController Tests")
class StudentControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private StudentRequestDto validRequest;
    private StudentResponseDto studentResponse;

    @BeforeEach
    void setUp() {
        validRequest = new StudentRequestDto(1L, "John", "Doe", "ACTIVE", 20);
        studentResponse = new StudentResponseDto(1L, "John", "Doe", "ACTIVE", 20);
    }

    @Nested
    @DisplayName("Create Student Endpoint Tests")
    class CreateStudentTests {

        @Test
        @DisplayName("Should create student successfully")
        void shouldCreateStudentSuccessfully() throws Exception {
            // Arrange
            when(studentService.createStudent(any(StudentRequestDto.class)))
                    .thenReturn(Mono.empty());

            // Act & Assert
            webTestClient.post()
                    .uri("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(validRequest))
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody().isEmpty();
        }

        @Test
        @DisplayName("Should return conflict when student already exists")
        void shouldReturnConflictWhenStudentAlreadyExists() throws Exception {
            // Arrange
            when(studentService.createStudent(any(StudentRequestDto.class)))
                    .thenReturn(Mono.error(new DuplicateStudentException(1L)));

            // Act & Assert
            webTestClient.post()
                    .uri("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(validRequest))
                    .exchange()
                    .expectStatus().is4xxClientError();
        }

        @Test
        @DisplayName("Should return bad request for invalid data")
        void shouldReturnBadRequestForInvalidData() throws Exception {
            // Arrange - Invalid request with null id
            StudentRequestDto invalidRequest = new StudentRequestDto(null, "John", "Doe", "ACTIVE", 20);

            // Act & Assert
            webTestClient.post()
                    .uri("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(invalidRequest))
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("Should return bad request for empty first name")
        void shouldReturnBadRequestForEmptyFirstName() throws Exception {
            // Arrange
            StudentRequestDto invalidRequest = new StudentRequestDto(1L, "", "Doe", "ACTIVE", 20);

            // Act & Assert
            webTestClient.post()
                    .uri("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(invalidRequest))
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("Should return bad request for invalid age")
        void shouldReturnBadRequestForInvalidAge() throws Exception {
            // Arrange - Age outside valid range
            StudentRequestDto invalidRequest = new StudentRequestDto(1L, "John", "Doe", "ACTIVE", 150);

            // Act & Assert
            webTestClient.post()
                    .uri("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(invalidRequest))
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("Should return bad request for invalid status")
        void shouldReturnBadRequestForInvalidStatus() throws Exception {
            // Arrange
            StudentRequestDto invalidRequest = new StudentRequestDto(1L, "John", "Doe", "INVALID_STATUS", 20);

            // Act & Assert
            webTestClient.post()
                    .uri("/api/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(invalidRequest))
                    .exchange()
                    .expectStatus().isBadRequest();
        }
    }

    @Nested
    @DisplayName("Get Active Students Endpoint Tests")
    class GetActiveStudentsTests {

        @Test
        @DisplayName("Should return active students successfully")
        void shouldReturnActiveStudentsSuccessfully() {
            // Arrange
            StudentResponseDto student1 = new StudentResponseDto(1L, "John", "Doe", "ACTIVE", 20);
            StudentResponseDto student2 = new StudentResponseDto(2L, "Jane", "Smith", "ACTIVE", 22);

            when(studentService.getActiveStudents())
                    .thenReturn(Flux.just(student1, student2));

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(200)
                    .jsonPath("$.message").isEqualTo("Students retrieved successfully")
                    .jsonPath("$.data").isArray()
                    .jsonPath("$.data.length()").isEqualTo(2)
                    .jsonPath("$.data[0].id").isEqualTo(1)
                    .jsonPath("$.data[0].firstName").isEqualTo("John")
                    .jsonPath("$.data[1].id").isEqualTo(2)
                    .jsonPath("$.data[1].firstName").isEqualTo("Jane");
        }

        @Test
        @DisplayName("Should return empty list when no active students exist")
        void shouldReturnEmptyListWhenNoActiveStudentsExist() {
            // Arrange
            when(studentService.getActiveStudents()).thenReturn(Flux.empty());

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(200)
                    .jsonPath("$.data").isArray()
                    .jsonPath("$.data.length()").isEqualTo(0);
        }

        @Test
        @DisplayName("Should handle service error gracefully")
        void shouldHandleServiceErrorGracefully() {
            // Arrange
            when(studentService.getActiveStudents())
                    .thenReturn(Flux.error(new RuntimeException("Database error")));

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().is5xxServerError();
        }
    }

    @Nested
    @DisplayName("Update Student Endpoint Tests")
    class UpdateStudentTests {

        @Test
        @DisplayName("Should update student successfully")
        void shouldUpdateStudentSuccessfully() throws Exception {
            // Arrange
            StudentRequestDto updateRequest = new StudentRequestDto(1L, "John Updated", "Doe Updated", "INACTIVE", 25);
            when(studentService.updateStudent(anyLong(), any(StudentRequestDto.class)))
                    .thenReturn(Mono.empty());

            // Act & Assert
            webTestClient.put()
                    .uri("/api/students/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(updateRequest))
                    .exchange()
                    .expectStatus().isNoContent()
                    .expectBody().isEmpty();
        }

        @Test
        @DisplayName("Should return not found when student does not exist")
        void shouldReturnNotFoundWhenStudentDoesNotExist() throws Exception {
            // Arrange
            when(studentService.updateStudent(anyLong(), any(StudentRequestDto.class)))
                    .thenReturn(Mono.error(new StudentNotFoundException(999L)));

            // Act & Assert
            webTestClient.put()
                    .uri("/api/students/999")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(validRequest))
                    .exchange()
                    .expectStatus().is4xxClientError();
        }

        @Test
        @DisplayName("Should return bad request for invalid update data")
        void shouldReturnBadRequestForInvalidUpdateData() throws Exception {
            // Arrange - Invalid request with null first name
            StudentRequestDto invalidRequest = new StudentRequestDto(1L, null, "Doe", "ACTIVE", 20);

            // Act & Assert
            webTestClient.put()
                    .uri("/api/students/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(invalidRequest))
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("Should handle service error during update")
        void shouldHandleServiceErrorDuringUpdate() throws Exception {
            // Arrange
            when(studentService.updateStudent(anyLong(), any(StudentRequestDto.class)))
                    .thenReturn(Mono.error(new RuntimeException("Database error")));

            // Act & Assert
            webTestClient.put()
                    .uri("/api/students/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(validRequest))
                    .exchange()
                    .expectStatus().is5xxServerError();
        }
    }

    @Nested
    @DisplayName("Get Active Students Summary Endpoint Tests")
    class GetActiveStudentsSummaryTests {

        @Test
        @DisplayName("Should return active students summary successfully")
        void shouldReturnActiveStudentsSummarySuccessfully() {
            // Arrange
            StudentSummary summary1 = new StudentSummary() {
                @Override
                public Long getId() { return 1L; }

                @Override
                public String getFirstName() { return "John"; }
            };

            StudentSummary summary2 = new StudentSummary() {
                @Override
                public Long getId() { return 2L; }

                @Override
                public String getFirstName() { return "Jane"; }
            };

            when(studentService.getActiveStudentsSummary())
                    .thenReturn(Flux.just(summary1, summary2));

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students/summary")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(200)
                    .jsonPath("$.message").isEqualTo("Students summary retrieved successfully")
                    .jsonPath("$.data").isArray()
                    .jsonPath("$.data.length()").isEqualTo(2)
                    .jsonPath("$.data[0].id").isEqualTo(1)
                    .jsonPath("$.data[0].firstName").isEqualTo("John")
                    .jsonPath("$.data[1].id").isEqualTo(2)
                    .jsonPath("$.data[1].firstName").isEqualTo("Jane");
        }

        @Test
        @DisplayName("Should return empty summary when no active students exist")
        void shouldReturnEmptySummaryWhenNoActiveStudentsExist() {
            // Arrange
            when(studentService.getActiveStudentsSummary()).thenReturn(Flux.empty());

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students/summary")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(200)
                    .jsonPath("$.data").isArray()
                    .jsonPath("$.data.length()").isEqualTo(0);
        }

        @Test
        @DisplayName("Should handle service error during summary retrieval")
        void shouldHandleServiceErrorDuringSummaryRetrieval() {
            // Arrange
            when(studentService.getActiveStudentsSummary())
                    .thenReturn(Flux.error(new RuntimeException("Database error")));

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students/summary")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().is5xxServerError();
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should handle CORS requests")
        void shouldHandleCorsRequests() {
            // Act & Assert - OPTIONS request
            webTestClient.options()
                    .uri("/api/students")
                    .exchange()
                    .expectStatus().isOk();
        }

        @Test
        @DisplayName("Should return proper content type")
        void shouldReturnProperContentType() {
            // Arrange
            when(studentService.getActiveStudents()).thenReturn(Flux.just(studentResponse));

            // Act & Assert
            webTestClient.get()
                    .uri("/api/students")
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().contentType(MediaType.APPLICATION_JSON);
        }
    }
}
