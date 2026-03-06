package com.scotiabank.students.repository;

import com.scotiabank.students.dto.response.StudentSummary;
import com.scotiabank.students.models.Student;
import com.scotiabank.students.models.enums.Status;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface StudentRepository
        extends ReactiveCrudRepository<Student, Long> {

    Flux<Student> findByStatus(Status status);

    @Query("SELECT id, first_name, last_name FROM student WHERE status = :status")
    Flux<StudentSummary> findSummaryByStatus(@Param("status") String status);
}