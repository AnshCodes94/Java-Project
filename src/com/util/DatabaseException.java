package com.util;

public class DatabaseException extends ApiException {
    public DatabaseException(String message, Throwable cause) {
        super(500, message, cause);
    }
}
