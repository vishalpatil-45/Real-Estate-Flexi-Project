package com.realestate.exceptions;

// Demonstrating Specific Exception Handling
public class DatabaseConnectivityException extends Exception {
    public DatabaseConnectivityException(String message) {
        super(message);
    }
    
    public DatabaseConnectivityException(String message, Throwable cause) {
        super(message, cause);
    }
}
