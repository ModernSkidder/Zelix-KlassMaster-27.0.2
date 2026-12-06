package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.constpool.ResolvedMethodRef;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.reflection.ReflectionArgumentKind;
import com.zelix.klassmaster.obfuscator.reflection.ValueFlowTracker;
import com.zelix.klassmaster.util.NestedMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

public class PropertiesLoadTracker implements ValueFlowTracker {
    public final MethodFlowAnalyzer analyzer;
    public NestedMultiMap visitedStates;
    public HashSet fileNameValues;

    public PropertiesLoadTracker(MethodFlowAnalyzer methodFlowAnalyzer) {
        this.analyzer = methodFlowAnalyzer;
        this.visitedStates = new NestedMultiMap(5, 97, 7);
        this.fileNameValues = ZKMUtils.createHashSet(13);
    }

    public HashSet getFileNameValues() {
        return this.fileNameValues;
    }

    @Override
    public void markVisited(int value, int value2, int bc) {
        this.visitedStates
                .addValue(MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value2), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(bc));
    }

    @Override
    public ValueFlowTracker getTrackerFrom(MethodFlowAnalyzer methodFlowAnalyzer) {
        return methodFlowAnalyzer.createPropertiesLoadTracker();
    }

    @Override
    public boolean isVisited(int value, int value2, int bc) {
        return this.visitedStates
                .containsValue(
                        MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(value2), MethodFlowAnalyzer.INTEGER_CACHE.valueOf(bc)
                );
    }

    @Override
    public boolean traceAtInstruction(ValueTraceFrame valueTraceFrame, int value,
            BasicBlock basicBlock) throws ZKMException, IOException {
        Instruction instruction1 = (Instruction) MethodFlowAnalyzer.getInstructions(this.analyzer).get(value);
        if (instruction1.getOpcode() != 182) {
            return false;
        }

        ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) ((ConstantRefInstruction) instruction1).getConstantPoolEntry();
        if (resolvedMethodRef.getReferencedClassName().equals("java/util/Properties") && resolvedMethodRef.getSignatureString().equals("load(Ljava/io/InputStream;)V")) {
            boolean flag = false;
            int startIndex = basicBlock.getStartIndex();
            int bc = value;

            while (!flag) {
                if (bc > startIndex) {
                    bc += -1;
                    Instruction instruction2 = (Instruction) MethodFlowAnalyzer.getInstructions(this.analyzer).get(bc);
                    if (instruction2.getOpcode() == 183) {
                        ResolvedMethodRef resolvedMethodRef1 = (ResolvedMethodRef) ((ConstantRefInstruction) instruction2).getConstantPoolEntry();
                        String referencedClassName = resolvedMethodRef1.getReferencedClassName();
                        String memberName = resolvedMethodRef1.getMemberName();

                        try {
                            if (memberName.equals("<init>")
                                    && (
                                    valueTraceFrame.memberLookup.isSubclass(referencedClassName, "java/io/InputStream")
                                            || valueTraceFrame.memberLookup.isSubclass(referencedClassName, "java/io/Reader")
                            )) {
                                List list1 = resolvedMethodRef1.getParameterTypes();
                                if (list1.size() == 1) {
                                    String text = (String) list1.get(0);
                                    if (text.length() > 2) {
                                        text = text.substring(1, text.length() - 1);
                                    }

                                    if (!text.equals("java/io/InputStream") && !text.equals("java/io/Reader")) {
                                        label81:
                                        if (text.equals("java/lang/String")) {
                                            MethodFlowAnalyzer methodFlowAnalyzer;
                                            if (!referencedClassName.equals("java/io/FileInputStream")) {
                                                if (!referencedClassName.equals("java/io/FileReader")) {
                                                    break label81;
                                                }

                                                methodFlowAnalyzer = this.analyzer;
                                            } else {
                                                methodFlowAnalyzer = this.analyzer;
                                            }

                                            int bd = MethodFlowAnalyzer.getFrameStates(methodFlowAnalyzer)[bc].getStack().length + 1;
                                            ValueTraceFrame valueTraceFrame1 = new ValueTraceFrame(this.analyzer, valueTraceFrame, ReflectionArgumentKind.NORMAL, 0, true);
                                            valueTraceFrame1.swapResults(this.fileNameValues);
                                            if (bc > startIndex) {
                                                this.analyzer.traceStackValueSource(valueTraceFrame1, basicBlock, bc, bd);
                                            } else {
                                                List list2 = basicBlock.getPredecessors();

                                                for (int i = 0; i < list2.size(); i++) {
                                                    BasicBlock basicBlock1 = (BasicBlock) list2.get(i);
                                                    this.analyzer.traceStackValueSource(valueTraceFrame1, basicBlock1, basicBlock1.getEndIndex() + 1, bd);
                                                }
                                            }

                                            flag = true;
                                            continue;
                                        }

                                        flag = true;
                                    }
                                }
                            } else {
                                flag = true;
                            }
                        } catch (ClassFileLoadException classFileLoadException) {
                            flag = true;
                        }
                    } else {
                        flag = true;
                    }
                } else {
                    flag = true;
                }
            }

            return true;
        }
        return false;
    }
}
