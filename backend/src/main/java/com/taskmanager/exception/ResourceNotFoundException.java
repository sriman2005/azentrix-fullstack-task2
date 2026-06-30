package com.taskmanager.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("Resource not found: %s with %s=%s", resourceName, fieldName, fieldValue));
    }
}
