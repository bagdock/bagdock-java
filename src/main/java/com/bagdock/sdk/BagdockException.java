package com.bagdock.sdk;

public class BagdockException extends RuntimeException {
    public BagdockException(String message) {
        super(message);
    }

    public BagdockException(String message, Throwable cause) {
        super(message, cause);
    }
}
