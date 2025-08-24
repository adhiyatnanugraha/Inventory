package com.sayurbox.backend.exceptions;

public class ErrorException extends RuntimeException {
    public ErrorException(String message, Throwable err) {
        super(message,err);
    }

    public ErrorException(String message) {
        super(message);
    }
}
