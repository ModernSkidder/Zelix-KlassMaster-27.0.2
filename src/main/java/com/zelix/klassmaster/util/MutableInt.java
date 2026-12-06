package com.zelix.klassmaster.util;

import com.zelix.klassmaster.classfile.insn.IntCounter;

import java.io.Serializable;

public class MutableInt implements IntCounter, Comparable, Serializable {
    private int Y;

    public MutableInt(int value) {
        this.Y = value;
    }

    public MutableInt() {
        this(0);
    }

    public int decrementAndGet() {
        this.Y--;
        return this.Y;
    }

    public int compareValue(MutableInt mutableInt1) {
        if (this.Y < mutableInt1.Y) {
            return -1;
        }
        return this.Y == mutableInt1.Y ? 0 : 1;
    }

    @Override
    public boolean equals(Object mutableInt) {
        return mutableInt != null && mutableInt instanceof MutableInt ? this.Y == ((MutableInt) mutableInt).Y : false;
    }

    @Override
    public int getValue() {
        return this.Y;
    }

    public void setValue(int value) {
        this.Y = value;
    }

    @Override
    public int addAndGet(int value) {
        this.Y += value;
        return this.Y;
    }

    @Override
    public int getAndIncrement() {
        return this.Y++;
    }

    @Override
    public int hashCode() {
        return this.Y;
    }

    @Override
    public int incrementAndGet() {
        return ++this.Y;
    }

    @Override
    public int compareTo(Object mutableInt) {
        return this.compareValue((MutableInt) mutableInt);
    }
}
