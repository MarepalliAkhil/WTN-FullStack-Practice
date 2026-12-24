package com.wipro.student.exception;

// Exercise 1: thrown when no student has the given id -> 404 Not Found
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(int id) {
        super("Student not found with id " + id);
    }
}
