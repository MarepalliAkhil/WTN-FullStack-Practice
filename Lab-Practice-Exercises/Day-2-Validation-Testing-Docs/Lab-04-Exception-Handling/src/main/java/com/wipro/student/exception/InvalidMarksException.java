package com.wipro.student.exception;

// Exercise 1: thrown when marks are outside 0-100 -> 400 Bad Request
public class InvalidMarksException extends RuntimeException {

    public InvalidMarksException(double marks) {
        super("Invalid marks " + marks + ": marks must be between 0 and 100");
    }
}
