package com.wipro.marksservice.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(int id) {
        super("Marks not found with id " + id);
    }
}
