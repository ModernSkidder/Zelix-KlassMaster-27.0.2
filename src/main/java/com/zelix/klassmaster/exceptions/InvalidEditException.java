package com.zelix.klassmaster.exceptions;

public class InvalidEditException extends ZKMProcessingException {
    public InvalidEditException(String text) {
        super(text);
    }
}
