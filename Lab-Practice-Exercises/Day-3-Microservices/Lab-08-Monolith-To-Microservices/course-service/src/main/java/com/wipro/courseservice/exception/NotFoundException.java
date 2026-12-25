package com.wipro.courseservice.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(int id) {
        super("Course not found with id " + id);
    }
}
