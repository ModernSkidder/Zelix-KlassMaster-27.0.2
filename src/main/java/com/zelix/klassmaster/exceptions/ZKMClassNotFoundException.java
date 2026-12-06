package com.zelix.klassmaster.exceptions;

public class ZKMClassNotFoundException extends ClassFileLoadException {
    public ZKMClassNotFoundException(String text, String text2) {
        super(text, text2);
    }
}
