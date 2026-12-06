package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.exceptions.ZKMProcessingException;

public class AutoReflectionException extends ZKMProcessingException {
    public AutoReflectionException(String text, Throwable throwable) {
        super(text, throwable);
    }
}
