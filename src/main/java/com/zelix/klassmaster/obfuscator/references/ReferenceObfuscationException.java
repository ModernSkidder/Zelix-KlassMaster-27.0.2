package com.zelix.klassmaster.obfuscator.references;

import com.zelix.klassmaster.exceptions.ZKMProcessingException;

public class ReferenceObfuscationException extends ZKMProcessingException {
    public ReferenceObfuscationException(String text, Throwable throwable) {
        super(text, throwable);
    }
}
