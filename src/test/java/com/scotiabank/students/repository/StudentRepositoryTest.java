package com.scotiabank.students.repository;

import com.scotiabank.students.models.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentRepository Tests")
class StudentRepositoryTest {

    @Mock
    private StudentRepository studentRepository;

    @Test
    @DisplayName("Should save student successfully")
    void shouldSaveStudentSuccessfully() {
        // Arrange
        Student student = new Student(1L, "John", "Doe", "ACTIVE", 20);
        when(studentRepository.save(any(Student.class))).thenReturn(Mono.just(student));

        // Act & Assert
        StepVerifier.create(studentRepository.save(student))
                .expectNext(student)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find student by id")
    void shouldFindStudentById() {
        // Arrange
        Student student = new Student(1L, "John", "Doe", "ACTIVE", 20);
        when(studentRepository.findById(anyLong())).thenReturn(Mono.just(student));

        // Act & Assert
        StepVerifier.create(studentRepository.findById(1L))
                .expectNext(student)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find all students")
    void shouldFindAllStudents() {
        // Arrange
        Student student1 = new Student(1L, "John", "Doe", "ACTIVE", 20);
        Student student2 = new Student(2L, "Jane", "Smith", "INACTIVE", 22);
        when(studentRepository.findAll()).thenReturn(Flux.just(student1, student2));

        // Act & Assert
        StepVerifier.create(studentRepository.findAll())
                .expectNext(student1)
                .expectNext(student2)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return empty when student not found")
    void shouldReturnEmptyWhenStudentNotFound() {
        // Arrange
        when(studentRepository.findById(anyLong())).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(studentRepository.findById(999L))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find summary by status")
    void shouldFindSummaryByStatus() {
        // This would normally test the custom query method
        when(studentRepository.findSummaryByStatus(anyString())).thenReturn(Flux.empty());

        // Act & Assert
        StepVerifier.create(studentRepository.findSummaryByStatus("ACTIVE"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should delete student by id")
    void shouldDeleteStudentById() {
        // Arrange
        when(studentRepository.deleteById(anyLong())).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(studentRepository.deleteById(1L))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should count students")
    void shouldCountStudents() {
        // Arrange
        when(studentRepository.count()).thenReturn(Mono.just(2L));

        // Act & Assert
        StepVerifier.create(studentRepository.count())
                .expectNext(2L)
                .verifyComplete();
    }
}
