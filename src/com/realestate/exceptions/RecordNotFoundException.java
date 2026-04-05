package com.realestate.exceptions;

// Demonstrating Specific Exception Handling
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
