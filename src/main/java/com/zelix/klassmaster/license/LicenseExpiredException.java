package com.zelix.klassmaster.license;

import com.zelix.klassmaster.exceptions.ZKMRuntimeException;

public class LicenseExpiredException extends ZKMRuntimeException {
    public LicenseExpiredException(String text) {
        super(text);
    }
}
