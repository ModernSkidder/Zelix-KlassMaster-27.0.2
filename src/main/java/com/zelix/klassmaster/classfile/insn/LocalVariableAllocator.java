package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.MethodInfo;

public class LocalVariableAllocator implements IntCounter {
    private final MethodInfo methodInfo;
    private final LocalVariableList localVariableList;
    public int nextIndex;
    public int startIndex;

    public LocalVariableAllocator(MethodInfo methodInfo1) {
        this.methodInfo = methodInfo1;
        this.nextIndex = methodInfo1.getLocalVariableCount();
        this.startIndex = this.nextIndex;
        this.localVariableList = methodInfo1.getLocalVariableList();
    }

    @Override
    public int getAndIncrement() {
        return this.nextIndex++;
    }

    @Override
    public int getValue() {
        return this.nextIndex;
    }

    @Override
    public int incrementAndGet() {
        return ++this.nextIndex;
    }

    @Override
    public int addAndGet(int value) {
        this.nextIndex += value;
        return this.nextIndex;
    }
}
