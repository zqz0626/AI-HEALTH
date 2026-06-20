package com.aihealth.exception;

public class AuthException extends BaseException {

    public AuthException(String message) {
        super(message, 401);
    }

    public AuthException(String message, int statusCode) {
        super(message, statusCode);
    }
}