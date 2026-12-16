package com.example.merchantservice.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        this("merchant", email);
    }

    public DuplicateEmailException(String resource, String email) {
        super("A " + resource + " with email " + email + " already exists");
    }
}
