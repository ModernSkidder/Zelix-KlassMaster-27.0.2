package com.zelix.klassmaster.classfile;

import java.util.Map;

public class FieldSignature {
    static {
        new FieldSignature("serialVersionUID", "J");
    }

    private final String name;
    private final String descriptor;
    private final int hash;

    public FieldSignature(String text, String text2) {
        this.name = text;
        this.descriptor = text2;
        this.hash = text.hashCode() ^ text2.hashCode();
    }

    private FieldSignature(String text, String text2, int hash) {
        this.name = text;
        this.descriptor = text2;
        this.hash = hash;
    }

    @Override
    public boolean equals(Object fieldSignature) {
        if (!(fieldSignature instanceof FieldSignature)) {
            return false;
        }

        FieldSignature fieldSignature1 = (FieldSignature) fieldSignature;
        return this.hash == fieldSignature1.hash && this.name.equals(fieldSignature1.name) && this.descriptor.equals(fieldSignature1.descriptor);
    }

    public String getName() {
        return this.name;
    }

    @Override
    public Object clone() {
        return new FieldSignature(this.name, this.descriptor, this.hash);
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    public String formatDeclaration(Map map1) {
        return MethodSignature.descriptorToJavaType(this.descriptor, map1) + " " + this.name;
    }
}
