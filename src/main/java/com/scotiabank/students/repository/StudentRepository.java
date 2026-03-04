package com.scotiabank.students.repository;

import com.scotiabank.students.models.Student;
import com.scotiabank.students.models.enums.Status;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface StudentRepository
        extends ReactiveCrudRepository<Student, Long> {

    Flux<Student> findByStatus(Status status);
}