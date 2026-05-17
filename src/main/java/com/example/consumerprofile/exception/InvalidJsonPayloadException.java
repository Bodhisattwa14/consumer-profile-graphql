package com.example.consumerprofile.exception;

public class InvalidJsonPayloadException extends RuntimeException {

    public InvalidJsonPayloadException(String message, Throwable cause) {
        super(message, cause);
    }
}
