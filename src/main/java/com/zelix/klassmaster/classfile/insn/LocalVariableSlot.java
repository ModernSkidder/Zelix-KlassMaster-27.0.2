package com.zelix.klassmaster.classfile.insn;

public class LocalVariableSlot implements LocalVariableIndex {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public final int insertionKind;
    private boolean wideFirstHalf;
    private boolean wideSecondHalf;
    private int index = -1;

    public LocalVariableSlot(int value) {
        this(value, 0);
    }

    public LocalVariableSlot(int value, boolean flag, boolean flag2) {
        this(value, flag, flag2, 0);
    }

    public LocalVariableSlot(int index, int insertionKind) {
        this.index = index;
        this.insertionKind = insertionKind;
    }

    public LocalVariableSlot(int index, boolean wideFirstHalf, boolean wideSecondHalf, int insertionKind) {
        this.index = index;
        this.insertionKind = insertionKind;
        this.wideFirstHalf = wideFirstHalf;
        this.wideSecondHalf = wideSecondHalf;
    }

    private static void staticInit() {}

    public void clearWideFirstHalf() {
        this.wideFirstHalf = false;
    }

    public void markWideSecondHalf() {
        this.wideSecondHalf = true;
    }

    @Override
    public int getIndex() {
        return this.index;
    }

    public void markWideFirstHalf() {
        this.wideFirstHalf = true;
    }

    @Override
    public boolean isInserted() {
        return this.insertionKind != 0;
    }

    public boolean needsWideIndex() {
        return this.index > 255;
    }

    public void clearWideSecondHalf() {
        this.wideSecondHalf = false;
    }

    @Override
    public int replaceIndex(int index) {
        int value = this.index;
        this.index = index;
        return value;
    }

    @Override
    public boolean isWideSecondHalf() {
        return this.wideSecondHalf;
    }

    @Override
    public boolean isWideFirstHalf() {
        return this.wideFirstHalf;
    }
}
