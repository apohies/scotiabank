package com.scotiabank.students.service.impl;
import com.scotiabank.students.dto.request.StudentRequestDto;
import com.scotiabank.students.dto.response.StudentResponseDto;
import com.scotiabank.students.exception.DuplicateStudentException;
import com.scotiabank.students.models.Student;
import com.scotiabank.students.models.enums.Status;
import com.scotiabank.students.repository.StudentRepository;
import com.scotiabank.students.service.StudentService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Mono<Void> createStudent(StudentRequestDto request) {
        return studentRepository.existsById(request.getId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateStudentException(request.getId()));
                    }
                    Student student = new Student(
                            request.getId(),
                            request.getFirstName(),
                            request.getLastName(),
                            request.getStatus(),
                            request.getAge()
                    );
                    return studentRepository.save(student);
                })
                .doOnSuccess(s -> System.out.println("Saved: " + s.getId()))
                .then();
    }

    @Override
    public Flux<StudentResponseDto> getActiveStudents() {
        return studentRepository.findAll()
                .doOnNext(s -> System.out.println("Found: " + s.getId() + " status: " + s.getStatus()))
                .filter(student -> Status.ACTIVE.equals(student.getStatus()))
                .map(student -> new StudentResponseDto(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getStatus(),
                        student.getAge()
                ));
    }
}