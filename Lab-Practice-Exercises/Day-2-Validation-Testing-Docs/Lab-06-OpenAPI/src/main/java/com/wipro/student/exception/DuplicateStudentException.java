package com.wipro.student.exception;

// Exercise 1: thrown when another student already uses the email -> 409 Conflict
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String email) {
        super("A student with email " + email + " already exists");
    }
}
