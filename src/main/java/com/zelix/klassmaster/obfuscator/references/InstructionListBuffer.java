package com.zelix.klassmaster.obfuscator.references;

import com.zelix.klassmaster.classfile.insn.LocalVariableList;

import java.util.ArrayList;

public class InstructionListBuffer {
    public final ArrayList instructions;
    public final LocalVariableList localVariables;

    public InstructionListBuffer(int value, String text) {
        this.instructions = new ArrayList(value);
        this.localVariables = new LocalVariableList(true, text, 5);
    }

    public LocalVariableList getLocalVariables() {
        return this.localVariables;
    }

    public ArrayList getInstructions() {
        return this.instructions;
    }
}
