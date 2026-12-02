package com.runtimedynamic.models;

public class InvalidPaymentException extends ValidationException {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
