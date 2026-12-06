package com.zelix.klassmaster.exceptions;

public class ClassLoadFailureException extends ZKMProcessingException {
    public ClassLoadFailureException(String text) {
        super(text);
    }
}
