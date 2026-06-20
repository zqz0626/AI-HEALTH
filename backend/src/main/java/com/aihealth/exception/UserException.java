package com.aihealth.exception;

public class UserException extends BaseException {

    public UserException(String message) {
        super(message, 400);
    }

    public UserException(String message, int statusCode) {
        super(message, statusCode);
    }
}