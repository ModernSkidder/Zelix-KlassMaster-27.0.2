package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.insn.BasicBlock;
import com.zelix.klassmaster.classfile.insn.MethodFlowAnalyzer;
import com.zelix.klassmaster.classfile.insn.ValueTraceFrame;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface ValueFlowTracker {
    void markVisited(int value, int value2, int bc);

    boolean traceAtInstruction(ValueTraceFrame valueTraceFrame, int value,
            BasicBlock basicBlock) throws ZKMException, IOException;

    ValueFlowTracker getTrackerFrom(MethodFlowAnalyzer methodFlowAnalyzer);

    boolean isVisited(int value, int value2, int bc);
}
