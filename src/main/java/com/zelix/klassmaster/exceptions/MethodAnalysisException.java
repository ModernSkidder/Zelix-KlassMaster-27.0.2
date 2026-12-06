package com.zelix.klassmaster.exceptions;

public class MethodAnalysisException extends ZKMProcessingException {
    private static final String DETAIL_SEPARATOR = " : '";
    public final String methodName;

    public MethodAnalysisException(String text, String text2) {
        super(text);
        this.methodName = text2;
    }

    @Override
    public String getMessage() {
        return super.getMessage() + DETAIL_SEPARATOR + this.getMethodName() + "'";
    }

    public String getMethodName() {
        return this.methodName;
    }
}
