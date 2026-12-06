package com.zelix.klassmaster.exceptions;

public class CorruptHierarchyException extends ZKMRuntimeException {
    public CorruptHierarchyException(String text, Throwable throwable) {
        super(text, throwable);
    }
}
