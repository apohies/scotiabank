package com.scotiabank.students.controller;



import com.scotiabank.students.dto.request.StudentRequestDto;
import com.scotiabank.students.dto.response.ApiResponse;
import com.scotiabank.students.dto.response.StudentResponseDto;
import com.scotiabank.students.dto.response.StudentSummary;
import com.scotiabank.students.models.Student;
import com.scotiabank.students.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Void> createStudent(@Valid @RequestBody StudentRequestDto request) {
        return studentService.createStudent(request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Mono<ApiResponse<List<StudentResponseDto>>> getActiveStudents() {
        return studentService.getActiveStudents()
                .collectList()
                .map(students -> new ApiResponse<>(200, "Students retrieved successfully", students));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDto request) {
        return studentService.updateStudent(id, request);
    }

    @GetMapping("/summary")
    @ResponseStatus(HttpStatus.OK)
    public Mono<ApiResponse<List<StudentSummary>>> getActiveStudentsSummary() {
        return studentService.getActiveStudentsSummary()
                .collectList()
                .map(students -> new ApiResponse<>(200, "Students summary retrieved successfully", students));
    }

}

