package com.wipro.studentservice.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(int id) {
        super("Student not found with id " + id);
    }
}
