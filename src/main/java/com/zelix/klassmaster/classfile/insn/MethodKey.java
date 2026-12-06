package com.zelix.klassmaster.classfile.insn;

public class MethodKey {
    private final String className;
    private final String methodName;
    private final String descriptor;
    private final int cachedHash;

    public MethodKey(String text, String text2, String text3) {
        this.className = text;
        this.methodName = text2;
        this.descriptor = text3;
        this.cachedHash = text.hashCode() ^ text2.hashCode() ^ text3.hashCode();
    }

    @Override
    public boolean equals(Object methodKey) {
        if (!(methodKey instanceof MethodKey)) {
            return false;
        }

        MethodKey methodKey1 = (MethodKey) methodKey;
        return this.cachedHash == methodKey1.cachedHash
                && this.className.equals(methodKey1.className)
                && this.methodName.equals(methodKey1.methodName)
                && this.descriptor.equals(methodKey1.descriptor);
    }

    @Override
    public int hashCode() {
        return this.cachedHash;
    }
}
