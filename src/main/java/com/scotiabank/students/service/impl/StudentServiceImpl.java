package com.scotiabank.students.service.impl;
import com.scotiabank.students.dto.request.StudentRequestDto;
import com.scotiabank.students.dto.response.StudentResponseDto;
import com.scotiabank.students.dto.response.StudentSummary;
import com.scotiabank.students.exception.DuplicateStudentException;
import com.scotiabank.students.exception.StudentNotFoundException;
import com.scotiabank.students.models.Student;
import com.scotiabank.students.models.enums.Status;
import com.scotiabank.students.repository.StudentRepository;
import com.scotiabank.students.service.StudentService;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;


    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;

    }


    @Override
    public Mono<Void> createStudent(StudentRequestDto request) {
        return studentRepository.findById(request.getId())
                .flatMap(existing ->
                        Mono.<Student>error(new DuplicateStudentException(request.getId()))
                )
                .switchIfEmpty(Mono.defer(() -> {
                    Student student = new Student(
                            request.getId(),
                            request.getFirstName(),
                            request.getLastName(),
                            request.getStatus(),
                            request.getAge()
                    );
                    return studentRepository.save(student);
                }))
                .then();
    }

    @Override
        public Flux<StudentResponseDto> getActiveStudents() {
        return studentRepository.findAll()
                .map(student -> new StudentResponseDto(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getStatus(),
                        student.getAge()
                ));
    }

    @Override
    public Flux<StudentResponseDto> getAllStudents() {
        return studentRepository.findAll()
                .map(student -> new StudentResponseDto(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getStatus(),
                        student.getAge()
                ));
    }

    @Override
    public Mono<Void> updateStudent(Long id, StudentRequestDto request) {
        return studentRepository.findById(id)
                .switchIfEmpty(Mono.error(new StudentNotFoundException(id)))
                .flatMap(existing -> studentRepository.save(applyUpdates(existing, request)))
                .then();
    }

    @Override
    public Flux<StudentSummary> getActiveStudentsSummary() {
        return studentRepository.findSummaryByStatus("ACTIVE");
    }

    private Student applyUpdates(Student existing, StudentRequestDto request) {
        existing.setFirstName(request.getFirstName());
        existing.setLastName(request.getLastName());
        existing.setStatus(request.getStatus());
        existing.setAge(request.getAge());
        existing.setNew(false);
        return existing;
    }





}