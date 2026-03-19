package com.clawledger.common;

public enum ErrorCode {
    BAD_REQUEST(4000000),
    UNAUTHORIZED(4010000),
    FORBIDDEN(4030000),
    NOT_FOUND(4040000),
    CONFLICT(4090000),
    VALIDATION_FAILED(4220000),
    INTERNAL_ERROR(5000000);

    private final int value;

    ErrorCode(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }
}
