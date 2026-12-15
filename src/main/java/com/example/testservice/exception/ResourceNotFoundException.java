package com.example.testservice.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(Long id) {
        super("Test with id " + id + " was not found");
    }
}
