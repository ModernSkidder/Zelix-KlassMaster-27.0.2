package com.zelix.klassmaster.exceptions;

public class ZKMRuntimeException extends RuntimeException {
    public ZKMRuntimeException(String text) {
        super(text);
    }

    public ZKMRuntimeException(String text, Throwable throwable) {
        super(text, throwable);
    }
}
