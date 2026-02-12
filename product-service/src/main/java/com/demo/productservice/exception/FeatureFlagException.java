package com.demo.productservice.exception;

public class FeatureFlagException extends RuntimeException {
    public FeatureFlagException(String message, Throwable cause) {
        super(message, cause);
    }
}
