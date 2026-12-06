package com.zelix.klassmaster.exceptions;

public class ClassFileLoadException extends ZKMProcessingException {
    public String className;

    public ClassFileLoadException(String text, String text2) {
        super(text2);
        this.className = text.replace('/', '.');
    }

    public ClassFileLoadException(String text) {
        super(text);
    }

    public String getClassName() {
        return this.className;
    }
}
