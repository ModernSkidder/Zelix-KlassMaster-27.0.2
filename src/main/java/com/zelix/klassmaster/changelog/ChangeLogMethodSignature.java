package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.MethodSignature;

public class ChangeLogMethodSignature extends MethodSignature {
    public final boolean parametersObfuscated;

    public ChangeLogMethodSignature(String text, String text2, String text3, boolean parametersObfuscated) {
        super(text, text2, text3);
        this.parametersObfuscated = parametersObfuscated;
    }

    public boolean isParametersObfuscated() {
        return this.parametersObfuscated;
    }
}
