package com.zelix.klassmaster.license;

import com.zelix.klassmaster.exceptions.ZKMRuntimeException;

public class EvaluationExpiredException extends ZKMRuntimeException {
    public EvaluationExpiredException(String text) {
        super(text);
    }
}
