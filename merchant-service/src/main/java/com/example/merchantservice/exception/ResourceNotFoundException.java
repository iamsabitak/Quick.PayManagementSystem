package com.example.merchantservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Long id) {
        super("Merchant with id " + id + " was not found");
    }
}
