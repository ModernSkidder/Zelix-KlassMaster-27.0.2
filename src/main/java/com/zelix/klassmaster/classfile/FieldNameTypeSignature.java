package com.zelix.klassmaster.classfile;

public class FieldNameTypeSignature extends MemberSignatureBase {
    public final String returnDescriptor;
    private final int hash;

    public FieldNameTypeSignature(String text, String text2, String text3) {
        super(text, text2);
        if (text3 != null) {
            if (text3.length() == 0) {
                this.returnDescriptor = null;
            } else {
                this.returnDescriptor = text3.intern();
            }
        } else {
            this.returnDescriptor = null;
        }

        this.hash = (text + text2).hashCode();
    }

    public FieldNameTypeSignature(String text, String text2) {
        super(text, text2);
        String text3 = text2.substring(this.parameterDescriptor.length());
        if (text3.length() == 0) {
            this.returnDescriptor = null;
        } else {
            this.returnDescriptor = text3.intern();
        }

        this.hash = (text + this.parameterDescriptor).hashCode();
    }

    public boolean hasReturnType() {
        return this.returnDescriptor != null;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    public boolean matchesMethod(MethodSignature methodSignature1) {
        return this.equals(methodSignature1.getNameTypeSignature());
    }

    @Override
    public final String getReturnDescriptor() {
        return this.returnDescriptor;
    }

    @Override
    public boolean equals(Object fieldNameTypeSignature) {
        if (fieldNameTypeSignature != null && fieldNameTypeSignature instanceof FieldNameTypeSignature) {
            FieldNameTypeSignature fieldNameTypeSignature1 = (FieldNameTypeSignature) fieldNameTypeSignature;
            return this.hash == fieldNameTypeSignature1.hash
                    && this.name == fieldNameTypeSignature1.name
                    && this.parameterDescriptor == fieldNameTypeSignature1.parameterDescriptor;
        }
        return false;
    }
}
