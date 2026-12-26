package com.wipro.marksservice.exception;

// thrown when Student Service or Course Service cannot be reached
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
