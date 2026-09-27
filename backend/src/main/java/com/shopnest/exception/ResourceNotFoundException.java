package com.shopnest.exception;

// Thrown by any service when a lookup by ID (or unique field) fails.
// Caught by GlobalExceptionHandler and converted into a 404 JSON response.
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
