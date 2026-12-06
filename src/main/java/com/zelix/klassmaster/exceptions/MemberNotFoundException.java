package com.zelix.klassmaster.exceptions;

public class MemberNotFoundException extends ZKMProcessingException {
    public MemberNotFoundException(String text) {
        super(text);
    }
}
