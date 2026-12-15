package com.example.merchantservice.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("A merchant with email " + email + " already exists");
    }
}
