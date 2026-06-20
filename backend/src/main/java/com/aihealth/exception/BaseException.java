package com.aihealth.exception;

public class BaseException extends RuntimeException {

    private int statusCode;

    public BaseException(String message) {
        super(message);
        this.statusCode = 500; // 默认500错误
    }

    public BaseException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }
}