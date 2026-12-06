package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.MethodInfo;

public class TraceMethodCandidate {
    public String methodNameAndDescriptor;
    public MethodInfo method;

    public TraceMethodCandidate(String text, MethodInfo methodInfo1) {
        this.methodNameAndDescriptor = text;
        this.method = methodInfo1;
    }
}
