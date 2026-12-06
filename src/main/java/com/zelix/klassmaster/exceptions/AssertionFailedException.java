package com.zelix.klassmaster.exceptions;

public class AssertionFailedException extends ZKMRuntimeException {
    public AssertionFailedException(String text) {
        super(text);
    }
}
