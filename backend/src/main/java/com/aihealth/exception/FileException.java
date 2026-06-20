package com.aihealth.exception;

public class FileException extends BaseException {

    public FileException(String message) {
        super(message, 400);
    }

    public FileException(String message, int statusCode) {
        super(message, statusCode);
    }
}