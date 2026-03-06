package com.scotiabank.students.exception;


public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(Long id) {
        super("Student with id " + id + " already exists");
    }

    public DuplicateStudentException(String firstName) {
        super("Student with first name '" + firstName + "' already exists");
    }
}