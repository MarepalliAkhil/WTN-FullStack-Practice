package com.wipro.monolith.common;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, int id) {
        super(what + " not found with id " + id);
    }
}
