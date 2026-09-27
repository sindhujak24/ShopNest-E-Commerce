package com.shopnest.exception;

// Thrown when trying to create something that must be unique (e.g. a
// category name, later a user's email) but already exists.
// Caught by GlobalExceptionHandler and converted into a 409 JSON response.
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
