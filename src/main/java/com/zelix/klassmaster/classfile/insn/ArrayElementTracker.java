package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.reflection.ReflectionArgumentKind;
import com.zelix.klassmaster.obfuscator.reflection.ValueFlowTracker;
import com.zelix.klassmaster.util.NestedMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class ArrayElementTracker implements ValueFlowTracker {
    public final MethodFlowAnalyzer flowAnalyzer;
    public Map elementValuesByIndex;
    public List warnings;
    public NestedMultiMap visitedStates;

    public ArrayElementTracker(MethodFlowAnalyzer methodFlowAnalyzer) {
        this.flowAnalyzer = methodFlowAnalyzer;
        this.elementValuesByIndex = ZKMUtils.createHashMap();
        this.warnings = new ArrayList();
        this.visitedStates = new NestedMultiMap(5, 97, 7);
    }

    public HashSet getElementValues(int value) {
        return (HashSet) this.elementValuesByIndex.get(MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value));
    }

    @Override
    public ValueFlowTracker getTrackerFrom(MethodFlowAnalyzer methodFlowAnalyzer) {
        return methodFlowAnalyzer.createArrayElementTracker();
    }

    public List getWarnings() {
        return this.warnings;
    }

    @Override
    public void markVisited(int value, int value2, int bc) {
        this.visitedStates
                .addValue(MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value2), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(bc));
    }

    @Override
    public boolean traceAtInstruction(ValueTraceFrame valueTraceFrame, int index,
            BasicBlock basicBlock) throws ZKMException, IOException {
        if (((Instruction) MethodFlowAnalyzer.getInstructions(this.flowAnalyzer).get(index)).getOpcode() != 83) {
            return false;
        }

        StackFrameState stackFrameState = MethodFlowAnalyzer.getFrameStates(this.flowAnalyzer)[index];
        ArrayList arrayList = new ArrayList();
        MethodFlowAnalyzer.collectIntConstantSources(
                this.flowAnalyzer, arrayList, basicBlock, index, stackFrameState.getStack().length + 1, ZKMUtils.createHashSet()
        );
        int value = stackFrameState.getStack().length + 2;
        HashSet hashSet = ZKMUtils.createHashSet(13);
        ValueTraceFrame valueTraceFrame1 = new ValueTraceFrame(this.flowAnalyzer, valueTraceFrame, ReflectionArgumentKind.CLASS_REFERENCE, 0);
        valueTraceFrame1.swapResults(hashSet);
        if (index > basicBlock.getStartIndex()) {
            this.flowAnalyzer.traceStackValueSource(valueTraceFrame1, basicBlock, index, value);
        } else {
            List list1 = basicBlock.getPredecessors();

            for (int i = 0; i < list1.size(); i++) {
                BasicBlock basicBlock1 = (BasicBlock) list1.get(i);
                this.flowAnalyzer.traceStackValueSource(valueTraceFrame1, basicBlock1, basicBlock1.getEndIndex() + 1, value);
            }
        }

        Integer integer = null;

        for (int i = 0; i < arrayList.size(); i++) {
            Object integer2 = arrayList.get(i);
            if (!(integer2 instanceof Integer)) {
                this.warnings.add("Could not determine element position at AALOAD : " + integer2);
                break;
            }

            if (integer == null) {
                integer = (Integer) integer2;
            } else if (!integer2.equals(integer)) {
                this.warnings.add("Multiple element positions possible at AALOAD : " + integer + ", " + integer2);
                break;
            }
        }

        if (integer != null) {
            this.elementValuesByIndex.put(integer, hashSet);
        } else {
            this.warnings.add("Could not determine element position at AALOAD");
        }

        return true;
    }

    @Override
    public boolean isVisited(int value, int value2, int bc) {
        return this.visitedStates
                .containsValue(
                        MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value2), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(bc)
                );
    }
}
