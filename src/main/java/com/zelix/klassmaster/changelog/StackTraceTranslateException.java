package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.exceptions.ZKMException;

public class StackTraceTranslateException extends ZKMException {
    public StackTraceTranslateException(String text) {
        super(text);
    }
}
