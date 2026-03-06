package com.scotiabank.students.service.impl;

import com.scotiabank.students.dto.request.StudentRequestDto;
import com.scotiabank.students.dto.response.StudentSummary;
import com.scotiabank.students.exception.DuplicateStudentException;
import com.scotiabank.students.exception.StudentNotFoundException;
import com.scotiabank.students.models.Student;
import com.scotiabank.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentServiceImpl Tests")
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    private StudentRequestDto validRequest;
    private Student existingStudent;

    @BeforeEach
    void setUp() {
        validRequest = new StudentRequestDto(1L, "John", "Doe", "ACTIVE", 20);
        existingStudent = new Student(1L, "John", "Doe", "ACTIVE", 20);
    }

    @Nested
    @DisplayName("Create Student Tests")
    class CreateStudentTests {

        @Test
        @DisplayName("Should create student successfully when student does not exist")
        void shouldCreateStudentSuccessfully() {
            // Arrange
            when(studentRepository.findById(1L)).thenReturn(Mono.empty());
            when(studentRepository.save(any(Student.class))).thenReturn(Mono.just(existingStudent));

            // Act & Assert
            StepVerifier.create(studentService.createStudent(validRequest))
                    .verifyComplete();

            verify(studentRepository).findById(1L);
            verify(studentRepository).save(any(Student.class));
        }

        @Test
        @DisplayName("Should throw DuplicateStudentException when student already exists")
        void shouldThrowDuplicateStudentExceptionWhenStudentExists() {
            // Arrange
            when(studentRepository.findById(1L)).thenReturn(Mono.just(existingStudent));

            // Act & Assert
            StepVerifier.create(studentService.createStudent(validRequest))
                    .expectError(DuplicateStudentException.class)
                    .verify();

            verify(studentRepository).findById(1L);
            verify(studentRepository, never()).save(any(Student.class));
        }

        @Test
        @DisplayName("Should handle repository error during creation")
        void shouldHandleRepositoryErrorDuringCreation() {
            // Arrange
            when(studentRepository.findById(1L)).thenReturn(Mono.empty());
            when(studentRepository.save(any(Student.class)))
                    .thenReturn(Mono.error(new RuntimeException("Database error")));

            // Act & Assert
            StepVerifier.create(studentService.createStudent(validRequest))
                    .expectError(RuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("Get Active Students Tests")
    class GetActiveStudentsTests {

        @Test
        @DisplayName("Should return all students successfully")
        void shouldReturnAllStudentsSuccessfully() {
            // Arrange
            Student student1 = new Student(1L, "John", "Doe", "ACTIVE", 20);
            Student student2 = new Student(2L, "Jane", "Smith", "INACTIVE", 22);

            when(studentRepository.findAll()).thenReturn(Flux.just(student1, student2));

            // Act & Assert
            StepVerifier.create(studentService.getActiveStudents())
                    .expectNextMatches(dto ->
                        dto.getId().equals(1L) &&
                        dto.getFirstName().equals("John") &&
                        dto.getLastName().equals("Doe") &&
                        dto.getStatus().equals("ACTIVE") &&
                        dto.getAge().equals(20))
                    .expectNextMatches(dto ->
                        dto.getId().equals(2L) &&
                        dto.getFirstName().equals("Jane") &&
                        dto.getLastName().equals("Smith") &&
                        dto.getStatus().equals("INACTIVE") &&
                        dto.getAge().equals(22))
                    .verifyComplete();

            verify(studentRepository).findAll();
        }

        @Test
        @DisplayName("Should return empty flux when no students exist")
        void shouldReturnEmptyFluxWhenNoStudentsExist() {
            // Arrange
            when(studentRepository.findAll()).thenReturn(Flux.empty());

            // Act & Assert
            StepVerifier.create(studentService.getActiveStudents())
                    .verifyComplete();

            verify(studentRepository).findAll();
        }

        @Test
        @DisplayName("Should handle repository error during retrieval")
        void shouldHandleRepositoryErrorDuringRetrieval() {
            // Arrange
            when(studentRepository.findAll()).thenReturn(Flux.error(new RuntimeException("Database error")));

            // Act & Assert
            StepVerifier.create(studentService.getActiveStudents())
                    .expectError(RuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("Get All Students Tests")
    class GetAllStudentsTests {

        @Test
        @DisplayName("Should return all students successfully")
        void shouldReturnAllStudentsSuccessfully() {
            // Arrange
            Student student1 = new Student(1L, "John", "Doe", "ACTIVE", 20);
            Student student2 = new Student(2L, "Jane", "Smith", "INACTIVE", 22);

            when(studentRepository.findAll()).thenReturn(Flux.just(student1, student2));

            // Act & Assert
            StepVerifier.create(studentService.getAllStudents())
                    .expectNextCount(2)
                    .verifyComplete();

            verify(studentRepository).findAll();
        }

        @Test
        @DisplayName("Should return empty flux when no students exist")
        void shouldReturnEmptyFluxWhenNoStudentsExist() {
            // Arrange
            when(studentRepository.findAll()).thenReturn(Flux.empty());

            // Act & Assert
            StepVerifier.create(studentService.getAllStudents())
                    .verifyComplete();

            verify(studentRepository).findAll();
        }
    }

    @Nested
    @DisplayName("Update Student Tests")
    class UpdateStudentTests {

        @Test
        @DisplayName("Should update student successfully when student exists")
        void shouldUpdateStudentSuccessfully() {
            // Arrange
            StudentRequestDto updateRequest = new StudentRequestDto(1L, "John Updated", "Doe Updated", "INACTIVE", 25);
            Student updatedStudent = new Student(1L, "John Updated", "Doe Updated", "INACTIVE", 25);

            when(studentRepository.findById(1L)).thenReturn(Mono.just(existingStudent));
            when(studentRepository.save(any(Student.class))).thenReturn(Mono.just(updatedStudent));

            // Act & Assert
            StepVerifier.create(studentService.updateStudent(1L, updateRequest))
                    .verifyComplete();

            verify(studentRepository).findById(1L);
            verify(studentRepository).save(any(Student.class));
        }

        @Test
        @DisplayName("Should throw StudentNotFoundException when student does not exist")
        void shouldThrowStudentNotFoundExceptionWhenStudentDoesNotExist() {
            // Arrange
            StudentRequestDto updateRequest = new StudentRequestDto(1L, "John Updated", "Doe Updated", "INACTIVE", 25);
            when(studentRepository.findById(1L)).thenReturn(Mono.empty());

            // Act & Assert
            StepVerifier.create(studentService.updateStudent(1L, updateRequest))
                    .expectError(StudentNotFoundException.class)
                    .verify();

            verify(studentRepository).findById(1L);
            verify(studentRepository, never()).save(any(Student.class));
        }

        @Test
        @DisplayName("Should handle repository error during update")
        void shouldHandleRepositoryErrorDuringUpdate() {
            // Arrange
            StudentRequestDto updateRequest = new StudentRequestDto(1L, "John Updated", "Doe Updated", "INACTIVE", 25);
            when(studentRepository.findById(1L)).thenReturn(Mono.just(existingStudent));
            when(studentRepository.save(any(Student.class)))
                    .thenReturn(Mono.error(new RuntimeException("Database error")));

            // Act & Assert
            StepVerifier.create(studentService.updateStudent(1L, updateRequest))
                    .expectError(RuntimeException.class)
                    .verify();
        }

        @Test
        @DisplayName("Should update all student fields correctly")
        void shouldUpdateAllStudentFieldsCorrectly() {
            // Arrange
            StudentRequestDto updateRequest = new StudentRequestDto(1L, "Updated First", "Updated Last", "INACTIVE", 30);

            when(studentRepository.findById(1L)).thenReturn(Mono.just(existingStudent));
            when(studentRepository.save(any(Student.class))).thenReturn(Mono.just(existingStudent));

            // Act
            StepVerifier.create(studentService.updateStudent(1L, updateRequest))
                    .verifyComplete();

            // Assert - verify the student was updated with correct values
            verify(studentRepository).save(argThat(student ->
                student.getFirstName().equals("Updated First") &&
                student.getLastName().equals("Updated Last") &&
                student.getStatus().equals("INACTIVE") &&
                student.getAge().equals(30) &&
                !student.isNew()
            ));
        }
    }

    @Nested
    @DisplayName("Get Active Students Summary Tests")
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

            when(studentRepository.findSummaryByStatus("ACTIVE"))
                    .thenReturn(Flux.just(summary1, summary2));

            // Act & Assert
            StepVerifier.create(studentService.getActiveStudentsSummary())
                    .expectNextMatches(summary ->
                        summary.getId().equals(1L) &&
                        summary.getFirstName().equals("John"))
                    .expectNextMatches(summary ->
                        summary.getId().equals(2L) &&
                        summary.getFirstName().equals("Jane"))
                    .verifyComplete();

            verify(studentRepository).findSummaryByStatus("ACTIVE");
        }

        @Test
        @DisplayName("Should return empty flux when no active students exist")
        void shouldReturnEmptyFluxWhenNoActiveStudentsExist() {
            // Arrange
            when(studentRepository.findSummaryByStatus("ACTIVE")).thenReturn(Flux.empty());

            // Act & Assert
            StepVerifier.create(studentService.getActiveStudentsSummary())
                    .verifyComplete();

            verify(studentRepository).findSummaryByStatus("ACTIVE");
        }

        @Test
        @DisplayName("Should handle repository error during summary retrieval")
        void shouldHandleRepositoryErrorDuringSummaryRetrieval() {
            // Arrange
            when(studentRepository.findSummaryByStatus("ACTIVE"))
                    .thenReturn(Flux.error(new RuntimeException("Database error")));

            // Act & Assert
            StepVerifier.create(studentService.getActiveStudentsSummary())
                    .expectError(RuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("ApplyUpdates Method Tests")
    class ApplyUpdatesTests {

        @Test
        @DisplayName("Should apply all updates correctly to existing student")
        void shouldApplyAllUpdatesCorrectlyToExistingStudent() {
            // Arrange
            Student student = new Student(1L, "Original", "Name", "ACTIVE", 20);
            StudentRequestDto request = new StudentRequestDto(1L, "New", "Updated", "INACTIVE", 25);

            when(studentRepository.findById(1L)).thenReturn(Mono.just(student));
            when(studentRepository.save(any(Student.class))).thenReturn(Mono.just(student));

            // Act
            StepVerifier.create(studentService.updateStudent(1L, request))
                    .verifyComplete();

            // Assert
            verify(studentRepository).save(argThat(savedStudent ->
                savedStudent.getFirstName().equals("New") &&
                savedStudent.getLastName().equals("Updated") &&
                savedStudent.getStatus().equals("INACTIVE") &&
                savedStudent.getAge().equals(25) &&
                !savedStudent.isNew()
            ));
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should handle multiple operations in sequence")
        void shouldHandleMultipleOperationsInSequence() {
            // Test createStudent followed by getActiveStudents
            when(studentRepository.findById(1L)).thenReturn(Mono.empty());
            when(studentRepository.save(any(Student.class))).thenReturn(Mono.just(existingStudent));
            when(studentRepository.findAll()).thenReturn(Flux.just(existingStudent));

            // Create student
            StepVerifier.create(studentService.createStudent(validRequest))
                    .verifyComplete();

            // Get all students
            StepVerifier.create(studentService.getActiveStudents())
                    .expectNextCount(1)
                    .verifyComplete();

            verify(studentRepository).findById(1L);
            verify(studentRepository).save(any(Student.class));
            verify(studentRepository).findAll();
        }
    }
}
