package com.scotiabank.students.service;

import com.scotiabank.students.dto.request.StudentRequestDto;
import com.scotiabank.students.dto.response.StudentResponseDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StudentService {

    Mono<Void> createStudent(StudentRequestDto request);

    Flux<StudentResponseDto> getActiveStudents();

    Flux<StudentResponseDto> getAllStudents();

    Mono<Void> updateStudent(Long id, StudentRequestDto request);
}