package com.zelix.klassmaster.proguard;

import com.zelix.klassmaster.exceptions.ZKMException;

public class ProGuardIncludeException extends ZKMException {
    public ProGuardIncludeException(String text) {
        super(text);
    }
}
