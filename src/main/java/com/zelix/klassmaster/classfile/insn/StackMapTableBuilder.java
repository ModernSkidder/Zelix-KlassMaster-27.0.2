package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.attribute.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPool;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public class StackMapTableBuilder {
    public static boolean[][][] maskCombinationCache = new boolean[21][][];
    public final MethodBytecode methodBytecode;
    public final MethodFlowAnalyzer flowAnalyzer;
    public final String methodDescription;
    private final NonNullList instructions;
    private final StackFrameState[] frameStates;

    public StackMapTableBuilder(MethodBytecode methodBytecode1,
            MethodFlowAnalyzer methodFlowAnalyzer) throws ZKMException, IOException {
        this.instructions = methodBytecode1.getInstructions();
        this.methodBytecode = methodBytecode1;
        this.flowAnalyzer = methodFlowAnalyzer;
        if (HiddenOptionFlags.STACK_MAP_USE_ALL_LOCALS) {
            this.frameStates = methodFlowAnalyzer.computeStackMapFrameStates();
        } else {
            this.frameStates = methodFlowAnalyzer.copyFrameStates();
        }

        this.methodDescription = methodBytecode1.getQualifiedMethodName();
    }

    public static boolean[][] pruneFixedLocalCombinations(int value, boolean[] flags, boolean[][] flagss) {
        boolean[][] flagss2 = flagss;

        for (int i = 0; i < flags.length; i++) {
            if (flags[i]) {
                boolean[][] array = new boolean[flagss2.length / 2][value];
                int bc = (int) Math.pow(2.0, i + 1);
                int bd = flagss.length / bc;
                boolean flag = true;
                int be = 0;
                int bf = 1;

                for (int j = 0; j < flagss2.length; j++) {
                    if (flag) {
                        System.arraycopy(flagss2[j], 0, array[be], 0, value);
                        be++;
                    }

                    if (++bf > bd) {
                        flag = !flag;
                        bf = 1;
                    }
                }

                flagss2 = array;
            }
        }

        return flagss2;
    }

    public static boolean[][] getLocalMaskCombinations(int index) {
        if (maskCombinationCache[index] == null) {
            int count = (int) Math.pow(2.0, index);
            boolean[][] array = new boolean[count][index];

            for (int i = 0; i < index; i++) {
                int bd = (int) Math.pow(2.0, i + 1);
                int be = count / bd;
                boolean flag = true;
                int bf = 0;

                for (int j = 0; j < count; j++) {
                    if (++bf > be) {
                        bf = 1;
                        flag = !flag;
                    }

                    array[j][i] = flag;
                }
            }

            maskCombinationCache[index] = array;
        }

        return maskCombinationCache[index];
    }

    public int findLastNonTopIndex(VerifierType[] verifierTypes) {
        int value = -1;

        for (int i = verifierTypes.length - 1; i >= 0; i += -1) {
            if (!verifierTypes[i].isTop()) {
                value = i;
                break;
            }
        }

        return value;
    }

    public StackMapTableFrame[] buildFrames(StackMapTableAttribute stackMapTableAttribute, ConstantPool constantPool1,
            Set set1, List list1, boolean flag, boolean flag2) throws ZKMException, IOException {
        boolean flag3 = flag;
        boolean flag4 = flag2;
        Integer[] integers = this.flowAnalyzer.getFrameLabelIndices();
        int count = integers.length;
        HashMap hashMap = ZKMUtils.createHashMap();
        HashMap hashMap1 = ZKMUtils.createHashMap();
        StackMapTableFrame[] stackMapTableFrames = new StackMapTableFrame[count];
        MutableInt mutableInt = new MutableInt(-1);
        ObservableHolder observableHolder = new ObservableHolder();
        ObservableHolder observableHolder1 = new ObservableHolder();
        if (this.frameStates.length > 0) {
            observableHolder.setValue(
                    VerificationTypeInfo.convertVerifierTypes(
                            stackMapTableAttribute, this.frameStates[0].getLocals(), constantPool1, set1, list1, true, hashMap, hashMap1
                    )
            );
            observableHolder1.setValue(new VerificationTypeInfo[0]);
        }

        if (flag3 || flag4) {
            for (int i = 0; i < count; i++) {
                int bc = integers[i];
                StackFrameState stackFrameState = this.frameStates[bc];
                if (stackFrameState.hasWideLocal()) {
                    flag3 = false;
                    flag4 = false;
                    break;
                }
            }
        }

        StackFrameState stackFrameState2 = this.frameStates[0];

        for (int i = 0; i < count; i++) {
            int be = integers[i];
            LabelInstruction labelInstruction = (LabelInstruction) this.instructions.get(be);
            StackFrameState stackFrameState1 = this.frameStates[be];
            if (stackFrameState1 == null) {
                ZKMAssert.assertNotNullMessage(
                        stackFrameState1,
                        new String[]{
                                "Dead instruction at ",
                                String.valueOf(be),
                                " : '",
                                this.methodDescription,
                                "' : ",
                                Integer.toHexString(labelInstruction.getUsageBits()),
                                " : ",
                                String.valueOf(labelInstruction.getOffset())
                        }
                );
            }

            if (flag4 && i >= count - 1) {
                stackMapTableFrames[i] = this.buildCompactFrame(
                        stackMapTableAttribute,
                        labelInstruction,
                        stackFrameState2,
                        stackFrameState1,
                        constantPool1,
                        set1,
                        list1,
                        mutableInt,
                        observableHolder1,
                        observableHolder,
                        hashMap,
                        hashMap1
                );
            } else {
                VerifierType[] verifierTypes;
                if (flag3) {
                    verifierTypes = stackFrameState1.getLocalsMaskedByLiveness();
                } else {
                    verifierTypes = stackFrameState1.getLocals();
                }

                stackMapTableFrames[i] = StackMapTableFrame.createFrame(
                        stackMapTableAttribute,
                        labelInstruction,
                        stackFrameState1.getStack(),
                        verifierTypes,
                        constantPool1,
                        set1,
                        list1,
                        mutableInt,
                        observableHolder1,
                        observableHolder,
                        hashMap,
                        hashMap1
                );
            }

            stackFrameState2 = stackFrameState1;
        }

        return stackMapTableFrames;
    }

    public StackMapTableFrame buildCompactFrame(StackMapTableAttribute stackMapTableAttribute,
            LabelInstruction labelInstruction, StackFrameState stackFrameState, StackFrameState stackFrameState1,
            ConstantPool constantPool1, Set set1, List list1, MutableInt mutableInt, ObservableHolder observableHolder,
            ObservableHolder observableHolder1, Map map1, Map map2) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState1.getLocals();
        VerifierType[] verifierTypes1 = stackFrameState1.getLocalsMaskedByLiveness();
        VerifierType[] verifierTypes2 = stackFrameState1.getStack();
        ArrayList arrayList1 = new ArrayList(list1);
        ArrayList arrayList2 = new ArrayList(list1);
        HashSet hashSet = ZKMUtils.createHashSetFrom(set1);
        MutableInt mutableInt2 = new MutableInt(mutableInt.getValue());
        ObservableHolder observableHolder4 = new ObservableHolder(observableHolder.getValue());
        ObservableHolder observableHolder5 = new ObservableHolder(observableHolder1.getValue());
        HashMap hashMap2 = ZKMUtils.copyToHashMap(map1);
        HashMap hashMap = ZKMUtils.copyToHashMap(map2);
        HashMap hashMap1 = hashMap2;
        ObservableHolder observableHolder2 = observableHolder5;
        ObservableHolder observableHolder3 = observableHolder4;
        MutableInt mutableInt1 = mutableInt2;
        ArrayList arrayList = arrayList1;
        StackMapTableFrame stackMapTableFrame = StackMapTableFrame.createFrame(
                stackMapTableAttribute,
                labelInstruction,
                verifierTypes2,
                verifierTypes,
                constantPool1,
                hashSet,
                arrayList,
                mutableInt1,
                observableHolder3,
                observableHolder2,
                hashMap1,
                hashMap
        );
        hashSet = ZKMUtils.createHashSetFrom(set1);
        mutableInt2 = new MutableInt(mutableInt.getValue());
        observableHolder4 = new ObservableHolder(observableHolder.getValue());
        observableHolder5 = new ObservableHolder(observableHolder1.getValue());
        hashMap2 = ZKMUtils.copyToHashMap(map1);
        hashMap = ZKMUtils.copyToHashMap(map2);
        hashMap1 = hashMap2;
        observableHolder2 = observableHolder5;
        observableHolder3 = observableHolder4;
        mutableInt1 = mutableInt2;
        arrayList = arrayList2;
        StackMapTableFrame.createFrame(
                stackMapTableAttribute,
                labelInstruction,
                verifierTypes2,
                verifierTypes1,
                constantPool1,
                hashSet,
                arrayList,
                mutableInt1,
                observableHolder3,
                observableHolder2,
                hashMap1,
                hashMap
        );
        boolean flag = false;
        VerifierType[] verifierTypes3 = new VerifierType[verifierTypes.length];
        System.arraycopy(verifierTypes, 0, verifierTypes3, 0, verifierTypes.length);
        StackMapFrameKind stackMapFrameKind = stackMapTableFrame.getFrameKind();
        if (stackMapFrameKind == StackMapFrameKind.APPEND) {
            int count = 0;

            for (VerificationTypeInfo verificationTypeInfo : (VerificationTypeInfo[]) observableHolder1.getValue()) {
                count += verificationTypeInfo.isCategory2() ? 2 : 1;
            }

            int bd = 0;

            for (VerificationTypeInfo verificationTypeInfo1 : ((AppendFrame) stackMapTableFrame).getAppendedLocals()) {
                bd += verificationTypeInfo1.isCategory2() ? 2 : 1;
            }

            for (int i = count + bd - 1; i >= count && !stackFrameState1.isLocalLive(i); i += -1) {
                verifierTypes3[i] = verifierTypes1[i];
                flag = true;
            }
        } else if (stackMapFrameKind == StackMapFrameKind.FULL) {
            if (verifierTypes2.length < 2) {
                VerificationTypeInfo[] verificationTypeInfos = (VerificationTypeInfo[]) observableHolder1.getValue();
                VerifierType[] verifierTypes4 = stackFrameState.getLocals();
                int bf = this.findLastNonTopIndex(verifierTypes4);
                int bg = this.findLastNonTopIndex(verifierTypes);
                int bh = -1;
                int bi = 0;

                while (bi <= bf && verifierTypes4[bi] == verifierTypes[bi]) {
                    bh = bi++;
                }

                if (bf < bg && bh == bf) {
                    bi = bg;

                    for (int i = bg; i >= bh + 1 && verifierTypes1[i].isTop(); i += -1) {
                        verifierTypes3[i] = verifierTypes1[i];
                        bi += -1;
                    }

                    if (bi != bf && (verifierTypes2.length != 0 || bi - bf > 3)) {
                        System.arraycopy(verifierTypes, 0, verifierTypes3, 0, verifierTypes.length);
                    } else {
                        flag = true;
                    }
                }
            }

            if (!flag) {
                for (int i = 0; i < verifierTypes.length; i++) {
                    VerifierType verifierType = verifierTypes[i];
                    VerifierType verifierType1 = verifierTypes1[i];
                    if (!verifierType.isUninitializedThis() && !verifierType.isTop() && verifierType1.isTop()) {
                        verifierTypes3[i] = verifierType1;
                        flag = true;
                    }
                }
            }
        }

        return flag
                ? StackMapTableFrame.createFrame(
                stackMapTableAttribute,
                labelInstruction,
                verifierTypes2,
                verifierTypes3,
                constantPool1,
                set1,
                list1,
                mutableInt,
                observableHolder,
                observableHolder1,
                map1,
                map2
        )
                : StackMapTableFrame.createFrame(
                stackMapTableAttribute,
                labelInstruction,
                verifierTypes2,
                verifierTypes,
                constantPool1,
                set1,
                list1,
                mutableInt,
                observableHolder,
                observableHolder1,
                map1,
                map2
        );
    }

    public boolean[][] getReducedMaskCombinations(int value, Integer[] integers, boolean[][] flagss) {
        boolean[] flags = this.findLivenessInvariantLocals(value, integers);
        return pruneFixedLocalCombinations(value, flags, flagss);
    }

    public StackMapTableFrame[] buildFramesWithMask(int count, Integer[] integers, boolean[] flags,
            StackMapTableAttribute stackMapTableAttribute, ConstantPool constantPool1, Set set1, List list1, Map map1,
            Map map2) throws ZKMException, IOException {
        MutableInt mutableInt = new MutableInt(-1);
        ObservableHolder observableHolder = new ObservableHolder();
        ObservableHolder observableHolder1 = new ObservableHolder();
        observableHolder.setValue(
                VerificationTypeInfo.convertVerifierTypes(stackMapTableAttribute, this.frameStates[0].getLocals(), constantPool1, set1, list1, true, map1, map2)
        );
        observableHolder1.setValue(new VerificationTypeInfo[0]);
        StackMapTableFrame[] stackMapTableFrames = new StackMapTableFrame[integers.length];

        for (int i = 0; i < integers.length; i++) {
            int bc = integers[i];
            LabelInstruction labelInstruction = (LabelInstruction) this.instructions.get(bc);
            StackFrameState stackFrameState = this.frameStates[bc];
            VerifierType[] verifierTypes = stackFrameState.getLocals();
            VerifierType[] verifierTypes1 = stackFrameState.getLocalsMaskedByLiveness();
            VerifierType[] verifierTypes2 = new VerifierType[count];

            for (int j = 0; j < count; j++) {
                if (flags[j]) {
                    verifierTypes2[j] = verifierTypes[j];
                } else {
                    verifierTypes2[j] = verifierTypes1[j];
                }

                if (j > 0) {
                    if (verifierTypes2[j].isWideSecondSlot() && !verifierTypes2[j - 1].isWide()) {
                        verifierTypes2[j] = VerifierType.TOP;
                    } else if (verifierTypes2[j - 1].isWide() && !verifierTypes2[j].isWideSecondSlot()) {
                        verifierTypes2[j] = VerifierType.WIDE_SECOND_SLOT;
                    }
                }
            }

            stackMapTableFrames[i] = StackMapTableFrame.createFrame(
                    stackMapTableAttribute,
                    labelInstruction,
                    stackFrameState.getStack(),
                    verifierTypes2,
                    constantPool1,
                    set1,
                    list1,
                    mutableInt,
                    observableHolder1,
                    observableHolder,
                    map1,
                    map2
            );
        }

        return stackMapTableFrames;
    }

    public StackMapTableFrame[] buildSmallestFrames(int index, StackMapTableAttribute stackMapTableAttribute,
            ConstantPool constantPool1, Set set1, List list1) throws ZKMException, IOException {
        ZKMAssert.assertTrue(index <= 20, new String[]{"Variable count : " + index + ">" + 20, this.methodBytecode.getDisplayLocationName()});
        Integer[] integers = this.flowAnalyzer.getFrameLabelIndices();
        StackMapTableFrame[] stackMapTableFrames = new StackMapTableFrame[integers.length];
        if (integers.length > 0 && this.frameStates.length > 0) {
            boolean[][] localMaskCombinations = getLocalMaskCombinations(index);
            localMaskCombinations = this.getReducedMaskCombinations(index, integers, localMaskCombinations);
            if (localMaskCombinations.length > 128) {
                boolean[][] array = new boolean[2][localMaskCombinations[0].length];
                System.arraycopy(localMaskCombinations[0], 0, array[0], 0, localMaskCombinations[0].length);
                System.arraycopy(localMaskCombinations[localMaskCombinations.length - 1], 0, array[1], 0, localMaskCombinations[1].length);
                localMaskCombinations = array;
            }

            int count2 = Integer.MAX_VALUE;
            int bc = -1;
            ArrayList arrayList = new ArrayList(list1);
            HashSet hashSet = ZKMUtils.createHashSetFrom(set1);

            for (int i = 0; i < localMaskCombinations.length; i++) {
                HashMap hashMap = ZKMUtils.createHashMap();
                HashMap hashMap1 = ZKMUtils.createHashMap();
                StackMapTableFrame[] stackMapTableFrames2 = new StackMapTableFrame[integers.length];
                StackMapTableFrame[] stackMapTableFrames1 = this.buildFramesWithMask(
                        index, integers, localMaskCombinations[i], stackMapTableAttribute, constantPool1, hashSet, arrayList, hashMap, hashMap1
                );
                int be = 0;

                for (StackMapTableFrame stackMapTableFrame : stackMapTableFrames1) {
                    be += stackMapTableFrame.getFrameSize();
                }

                if (be < count2) {
                    count2 = be;
                    bc = i;
                }
            }

            HashMap hashMap2 = ZKMUtils.createHashMap();
            HashMap hashMap3 = ZKMUtils.createHashMap();
            stackMapTableFrames = this.buildFramesWithMask(index, integers, localMaskCombinations[bc], stackMapTableAttribute, constantPool1, set1, list1, hashMap2, hashMap3);
        }

        return stackMapTableFrames;
    }

    public boolean[] findLivenessInvariantLocals(int count, Integer[] integers) {
        boolean[] array = new boolean[count];

        for (int i = 0; i < array.length; i++) {
            array[i] = true;
        }

        StringBuilder[] stringBuilders1 = new StringBuilder[count];
        StringBuilder[] stringBuilders = new StringBuilder[count];

        for (int i = 0; i < integers.length; i++) {
            if (i == 0) {
                for (int j = 0; j < count; j++) {
                    stringBuilders1[j] = new StringBuilder();
                    stringBuilders[j] = new StringBuilder();
                }
            }

            int bf = integers[i];
            StackFrameState stackFrameState = this.frameStates[bf];
            VerifierType[] verifierTypes = stackFrameState.getLocals();
            VerifierType[] verifierTypes1 = stackFrameState.getLocalsMaskedByLiveness();

            for (int j = 0; j < count; j++) {
                stringBuilders1[j].append(verifierTypes[j] + ";");
                stringBuilders[j].append(verifierTypes1[j] + ";");
                if (array[j] && !verifierTypes[j].equals(verifierTypes1[j])) {
                    array[j] = false;
                }
            }
        }

        return array;
    }
}
