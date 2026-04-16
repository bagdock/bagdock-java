package com.bagdock.sdk;

public class BagdockApiException extends BagdockException {

    private final int statusCode;
    private final String errorCode;

    public BagdockApiException(int statusCode, String errorCode, String message) {
        super(String.format("API error %d: %s — %s", statusCode, errorCode, message));
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
