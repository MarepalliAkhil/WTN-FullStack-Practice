package com.wipro.marksservice.exception;

// thrown when marks refer to a student or course that the other service does not have
public class BadReferenceException extends RuntimeException {

    public BadReferenceException(String message) {
        super(message);
    }
}
