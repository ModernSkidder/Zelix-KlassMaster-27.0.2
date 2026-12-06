package com.zelix.klassmaster.classfile.insn;

public class UnknownOpcodeException extends Exception {
    public UnknownOpcodeException(String text) {
        super(text);
    }
}
