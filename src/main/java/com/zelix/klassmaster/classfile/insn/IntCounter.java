package com.zelix.klassmaster.classfile.insn;

public interface IntCounter {
    int getValue();

    int addAndGet(int value);

    int incrementAndGet();

    int getAndIncrement();
}
