package com.zelix.klassmaster.obfuscator.parameters;

import com.zelix.klassmaster.classfile.insn.MethodBytecode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParameterUsageInfo {
    private static final String OBJECT_DESCRIPTOR = "Ljava/lang/Object;";
    public final MethodBytecode methodBytecode;
    public final String typeDescriptor;
    private final int parameterIndex;
    public List usageIndices;
    public boolean storedTo;
    public boolean requiresCast;
    public boolean unpackAtEntry;

    public ParameterUsageInfo(MethodBytecode methodBytecode1, int parameterIndex, String text) {
        this.methodBytecode = methodBytecode1;
        this.usageIndices = new ArrayList();
        this.storedTo = false;
        this.requiresCast = true;
        this.unpackAtEntry = true;
        this.parameterIndex = parameterIndex;
        this.typeDescriptor = text;
        if (text.equals(OBJECT_DESCRIPTOR)) {
            this.markNoCastRequired();
        }
    }

    public int getFirstUsageIndex() {
        return (Integer) this.usageIndices.get(0);
    }

    public void addUsage(int value, boolean flag) {
        this.usageIndices.add(value);
        if (flag) {
            this.storedTo = true;
        }
    }

    public String getTypeDescriptor() {
        return this.typeDescriptor;
    }

    public void markUnpackAtUse() {
        this.unpackAtEntry = false;
    }

    public boolean isUnpackedAtEntry() {
        return this.unpackAtEntry;
    }

    public List getUsageIndices() {
        return Collections.unmodifiableList(this.usageIndices);
    }

    public void markNoCastRequired() {
        this.requiresCast = false;
    }

    public boolean hasSingleUsage() {
        return this.usageIndices.size() == 1;
    }

    public boolean isStoredTo() {
        return this.storedTo;
    }

    public boolean isCastRequired() {
        return this.requiresCast;
    }
}
