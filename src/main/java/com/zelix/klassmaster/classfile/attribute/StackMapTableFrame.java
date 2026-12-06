package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPool;
import com.zelix.klassmaster.classfile.insn.LabelInstruction;
import com.zelix.klassmaster.classfile.insn.VerifierType;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MutableInt;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMAssert;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class StackMapTableFrame extends StackMapFrame {
    public StackMapTableFrame(ClassFileComponent classFileComponent) {
        super(classFileComponent);
    }

    public static StackMapTableFrame readFrame(StackMapTableAttribute stackMapTableAttribute,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap, ListMultimap listMultimap1,
            PrintWriter printWriter, MutableInt mutableInt, Map map1, Map map2) throws IOException {
        StackMapTableFrame stackMapTableFrame = null;
        int index = classFileInputStream.readUnsignedByte();
        if (index == 255) {
            stackMapTableFrame = new FullStackMapFrame(
                    stackMapTableAttribute, classFileInputStream, listMultimap, listMultimap1, printWriter, mutableInt, map1, map2
            );
        } else if (index == 251) {
            stackMapTableFrame = new SameFrameExtended(stackMapTableAttribute, classFileInputStream, listMultimap, mutableInt);
        } else if (index >= 0 && index <= 63) {
            stackMapTableFrame = new SameFrame(index, stackMapTableAttribute, listMultimap, mutableInt);
        } else if (index >= 64 && index <= 127) {
            stackMapTableFrame = new SameLocalsOneStackItemFrame(
                    index, stackMapTableAttribute, classFileInputStream, listMultimap, listMultimap1, printWriter, mutableInt, map1, map2
            );
        } else if (index == 247) {
            stackMapTableFrame = new SameLocals1StackItemExtendedFrame(
                    stackMapTableAttribute, classFileInputStream, listMultimap, listMultimap1, printWriter, mutableInt, map1, map2
            );
        } else if (index >= 248 && index <= 250) {
            stackMapTableFrame = new ChopFrame(index, stackMapTableAttribute, classFileInputStream, listMultimap, mutableInt);
        } else if (index >= 252 && index <= 254) {
            stackMapTableFrame = new AppendFrame(
                    index, stackMapTableAttribute, classFileInputStream, listMultimap, listMultimap1, printWriter, mutableInt, map1, map2
            );
        } else {
            ZKMAssert.assertTrue(false, new String[]{"Invalid StackMapTable frame type '" + index + "' in '" + stackMapTableAttribute.getMethodDescription() + "'"});
        }

        return stackMapTableFrame;
    }

    public static boolean areTypesEqual(VerificationTypeInfo[] verificationTypeInfos,
            VerificationTypeInfo[] verificationTypeInfos1) {
        if (verificationTypeInfos.length == verificationTypeInfos1.length) {
            for (int i = 0; i < verificationTypeInfos.length; i++) {
                if (!verificationTypeInfos[i].isSameType(verificationTypeInfos1[i])) {
                    return false;
                }
            }

            return true;
        }
        return false;
    }

    public static StackMapTableFrame createFrame(StackMapTableAttribute stackMapTableAttribute,
            LabelInstruction labelInstruction, VerifierType[] verifierTypes, VerifierType[] verifierTypes1,
            ConstantPool constantPool1, Set set1, List list1, MutableInt mutableInt, ObservableHolder observableHolder,
            ObservableHolder observableHolder1, Map map1, Map map2) throws ZKMException, IOException {
        int offset = labelInstruction.getOffset();
        int value = mutableInt.getValue();
        int index;
        if (value == -1) {
            index = offset;
        } else {
            index = offset - value - 1;
        }

        mutableInt.setValue(offset);
        VerificationTypeInfo[] verificationTypeInfos = (VerificationTypeInfo[]) observableHolder1.getValue();
        VerificationTypeInfo[] verificationTypeInfos1 = VerificationTypeInfo.convertVerifierTypes(
                stackMapTableAttribute, verifierTypes1, constantPool1, set1, list1, true, map1, map2
        );
        VerificationTypeInfo[] verificationTypeInfos2 = VerificationTypeInfo.convertVerifierTypes(
                stackMapTableAttribute, verifierTypes, constantPool1, set1, list1, false, map1, map2
        );
        boolean flag = areTypesEqual(verificationTypeInfos, verificationTypeInfos1);
        StackMapTableFrame stackMapTableFrame = null;
        int bd = -1;
        if (HiddenOptionFlags.FORCE_FULL_STACK_MAP_FRAMES) {
            bd = 255;
            stackMapTableFrame = new FullStackMapFrame(stackMapTableAttribute, index, labelInstruction, verificationTypeInfos2, verificationTypeInfos1);
        } else {
            label95:
            if (flag && verificationTypeInfos2.length == 0) {
                short bj;
                if (index >= 0) {
                    if (index <= 63) {
                        bd = index;
                        stackMapTableFrame = new SameFrame(stackMapTableAttribute, bd, labelInstruction);
                        break label95;
                    }

                    bj = 251;
                } else {
                    bj = 251;
                }

                bd = bj;
                stackMapTableFrame = new SameFrameExtended(stackMapTableAttribute, labelInstruction, index);
            } else {
                label86:
                if (flag && verificationTypeInfos2.length == 1) {
                    short bk;
                    if (index >= 0) {
                        if (index <= 63) {
                            bd = index + 64;
                            stackMapTableFrame = new SameLocalsOneStackItemFrame(stackMapTableAttribute, bd, labelInstruction, verificationTypeInfos2[0]);
                            break label86;
                        }

                        bk = 247;
                    } else {
                        bk = 247;
                    }

                    bd = bk;
                    stackMapTableFrame = new SameLocals1StackItemExtendedFrame(stackMapTableAttribute, index, labelInstruction, verificationTypeInfos2[0]);
                } else if (verificationTypeInfos2.length == 0) {
                    int be = verificationTypeInfos.length - verificationTypeInfos1.length;
                    if (be >= 1 && be <= 3) {
                        boolean flag2 = true;

                        for (int i = 0; i < verificationTypeInfos1.length; i++) {
                            if (!verificationTypeInfos[i].isSameType(verificationTypeInfos1[i])) {
                                flag2 = false;
                                break;
                            }
                        }

                        if (flag2) {
                            bd = 251 - be;
                            stackMapTableFrame = new ChopFrame(stackMapTableAttribute, bd, index, labelInstruction);
                        }
                    }

                    if (bd == -1) {
                        int bh = verificationTypeInfos1.length - verificationTypeInfos.length;
                        if (bh >= 1 && bh <= 3) {
                            boolean flag3 = true;

                            for (int i = 0; i < verificationTypeInfos.length; i++) {
                                if (!verificationTypeInfos[i].isSameType(verificationTypeInfos1[i])) {
                                    flag3 = false;
                                    break;
                                }
                            }

                            if (flag3) {
                                bd = 251 + bh;
                                int bi = bh;
                                VerificationTypeInfo[] verificationTypeInfos3 = new VerificationTypeInfo[bi];
                                System.arraycopy(verificationTypeInfos1, verificationTypeInfos1.length - bi, verificationTypeInfos3, 0, bi);
                                stackMapTableFrame = new AppendFrame(stackMapTableAttribute, bd, index, labelInstruction, verificationTypeInfos3);
                            }
                        }
                    }
                }
            }
        }

        if (bd == -1) {
            stackMapTableFrame = new FullStackMapFrame(stackMapTableAttribute, index, labelInstruction, verificationTypeInfos2, verificationTypeInfos1);
        }

        observableHolder1.setValue(verificationTypeInfos1);
        observableHolder.setValue(verificationTypeInfos2);
        return stackMapTableFrame;
    }

    public final StackMapFrameKind getFrameKind() {
        int frameType = this.getFrameType();
        if (frameType >= 0 && frameType <= 63) {
            return StackMapFrameKind.SAME;
        } else if (frameType >= 64 && frameType <= 127) {
            return StackMapFrameKind.SAME_LOCALS_1_STACK_ITEM;
        } else if (frameType == 247) {
            return StackMapFrameKind.SAME_LOCALS_1_STACK_ITEM_EXTENDED;
        } else if (frameType >= 248 && frameType <= 250) {
            return StackMapFrameKind.CHOP;
        } else if (frameType == 251) {
            return StackMapFrameKind.SAME_EXTENDED;
        } else if (frameType >= 252 && frameType <= 254) {
            return StackMapFrameKind.APPEND;
        } else {
            return frameType == 255 ? StackMapFrameKind.FULL : null;
        }
    }

    public final void writeFrame(DataOutputStream dataOutputStream) throws IOException {
        this.writeRemapped(dataOutputStream, null);
    }

    public abstract int getFrameType();

    public abstract void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException;

    @Override
    public final String getHolderTypeName(Object context, Object context2, Object context3) {
        return "StackMapTable";
    }
}
