package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.classfile.hierarchy.CommonSuperTypeResolver;
import com.zelix.klassmaster.exceptions.ClassFileLoadException;
import com.zelix.klassmaster.exceptions.StackAnalysisException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.*;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConstantRefInstruction extends Instruction
        implements ConstantPoolOperand, StringConstantReplaceable, ClassConstantReplaceable, MemberRefReplaceable,
        ConstantIntegerReplacer, LongConstantReplaceable, InvokeDynamicConstantReplaceable {
    public ConstantPoolEntry constantEntry;

    public ConstantRefInstruction(int value, ConstantPoolEntry constantPoolEntry) {
        super(value);
        this.constantEntry = constantPoolEntry;
    }

    public ConstantRefInstruction(int value, ClassFileInputStream classFileInputStream,
            ConstantPoolProvider constantPoolProvider, ListMultimap listMultimap, ListMultimap listMultimap1,
            ListMultimap listMultimap2, ListMultimap listMultimap3, ListMultimap listMultimap4) throws IOException {
        super(value);
        int value2 = classFileInputStream.readUnsignedShort();
        this.constantEntry = constantPoolProvider.getConstantPoolEntry(value2);
        switch (LdcConstantSwitchMap.CONSTANT_TAG_SWITCH_MAP[this.constantEntry.getTag().ordinal()]) {
            case 1:
                listMultimap3.addValue((ResolvedClassConstant) this.constantEntry, this);
                break;
            case 2:
                listMultimap.addValue((ResolvedStringConstant) this.constantEntry, this);
                break;
            case 3:
                listMultimap1.addValue((ConstantInteger) this.constantEntry, this);
                break;
            case 4:
                listMultimap2.addValue((ConstantLong) this.constantEntry, this);
                break;
            case 5:
            case 6:
            case 7:
                listMultimap4.addValue((ResolvedMemberRef) this.constantEntry, this);
        }
    }

    @Override
    public final boolean isMethodInvoke() {
        switch (this.opcode) {
            case 182:
            case 183:
            case 184:
            case 185:
                return true;
            default:
                return false;
        }
    }

    @Override
    public final boolean pushesWideValue() {
        switch (this.opcode) {
            case 19:
            case 179:
            case 181:
            case 187:
            case 189:
            case 192:
            case 193:
            case 197:
                return false;
            case 20:
                return true;
            case 178:
            case 180:
                String stackFieldType = ((ResolvedFieldRef) this.constantEntry).getStackFieldType();
                return stackFieldType != null && (stackFieldType.equals("J") || stackFieldType.equals("D"));
            case 182:
            case 183:
            case 184:
            case 185:
                String stackReturnType = ((ResolvedMethodRef) this.constantEntry).getStackReturnType();
                return stackReturnType != null && (stackReturnType.equals("J") || stackReturnType.equals("D"));
            case 186:
                String stackReturnType2 = ((ResolvedInvokeDynamic) this.constantEntry).getStackReturnType();
                return stackReturnType2 != null && (stackReturnType2.equals("J") || stackReturnType2.equals("D"));
            default:
                ZKMAssert.assertTrue(false, new String[]{"invalid opcode " + this.opcode});
                return false;
        }
    }

    @Override
    public final void replaceMemberRef(ResolvedMemberRef resolvedMemberRef, ResolvedMemberRef resolvedMemberRef1) {
        if (this.constantEntry == resolvedMemberRef) {
            this.constantEntry = resolvedMemberRef1;
        }
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeShort(this.constantEntry.getIndex());
    }

    @Override
    public String toAssembly() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.getMnemonic());
        stringBuilder.append(' ');
        stringBuilder.append(this.constantEntry.getAbbreviatedValue());
        return stringBuilder.toString();
    }

    @Override
    public Instruction adjustLdcWidth(Map map1) {
        if (this.opcode == 19) {
            ConstantPoolEntry constantPoolEntry1 = (ConstantPoolEntry) ZKMUtils.mapOrSelf(this.constantEntry, map1);
            ConstantPoolEntry constantPoolEntry;
            if (constantPoolEntry1 != null) {
                constantPoolEntry = constantPoolEntry1;
            } else {
                constantPoolEntry = this.constantEntry;
            }

            return constantPoolEntry.getIndex() <= 255 ? new LdcInstruction(this.constantEntry) : null;
        }
        return null;
    }

    @Override
    public boolean isIntConstantLdc() {
        return this.opcode == 19 && this.constantEntry instanceof ConstantInteger;
    }

    @Override
    public boolean isStringConstantLoad() {
        return this.opcode == 19 && this.constantEntry instanceof ResolvedStringConstant;
    }

    @Override
    public boolean isFieldStore() {
        switch (this.opcode) {
            case 179:
            case 181:
                return true;
            default:
                return false;
        }
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context,
            Object commonSuperTypeResolver, Object context2) throws ZKMException, IOException {
        String text = (String) context2;
        boolean flag = (Boolean) context;
        CommonSuperTypeResolver commonSuperTypeResolver1 = (CommonSuperTypeResolver) commonSuperTypeResolver;
        new TruncatedStringDisplay(text);
        VerifierType[] verifierTypes = stackFrameState.getLocals();
        VerifierType[] verifierTypes1 = stackFrameState.getStack();
        int index = verifierTypes1.length;
        SubroutineLocalsBitSet subroutineLocalsBitSet = stackFrameState.getSubroutineLocals();
        Set set1 = stackFrameState.getHeldMonitors();
        switch (this.opcode) {
            case 19:
                VerifierType[] verifierTypes11 = VerifierType.createArray(index + 1);
                System.arraycopy(verifierTypes1, 0, verifierTypes11, 0, index);
                if (this.constantEntry instanceof LoadableConstant) {
                    String typeName = ((LoadableConstant) this.constantEntry).getTypeName();
                    if (typeName.equals("integer")) {
                        verifierTypes11[index] = VerifierType.INT;
                    } else if (typeName.equals("string")) {
                        verifierTypes11[index] = VerifierType.STRING;
                    } else if (typeName.equals("float")) {
                        verifierTypes11[index] = VerifierType.FLOAT;
                    }
                } else if (this.constantEntry instanceof ResolvedClassConstant) {
                    verifierTypes11[index] = VerifierType.CLASS;
                } else if (this.constantEntry instanceof ResolvedMethodType) {
                    verifierTypes11 = VerifierType.createArray(index + 1);
                    System.arraycopy(verifierTypes1, 0, verifierTypes11, 0, index);
                    verifierTypes11[index] = VerifierType.forDescriptor("Ljava/lang/invoke/MethodType;");
                } else if (this.constantEntry instanceof ResolvedMethodHandleConstant) {
                    verifierTypes11 = VerifierType.createArray(index + 1);
                    System.arraycopy(verifierTypes1, 0, verifierTypes11, 0, index);
                    verifierTypes11[index] = VerifierType.forDescriptor("Ljava/lang/invoke/MethodHandle;");
                } else if (this.constantEntry instanceof ResolvedConstantDynamic) {
                    verifierTypes11 = VerifierType.createArray(index + 1);
                    System.arraycopy(verifierTypes1, 0, verifierTypes11, 0, index);
                    ResolvedConstantDynamic resolvedConstantDynamic = (ResolvedConstantDynamic) this.constantEntry;
                    String stackReturnType = resolvedConstantDynamic.getStackReturnType();
                    verifierTypes11[index] = VerifierType.forDescriptor(stackReturnType);
                }

                return new StackFrameState(verifierTypes11, verifierTypes, subroutineLocalsBitSet, set1);
            case 20:
                VerifierType[] verifierTypes10 = VerifierType.createArray(index + 1);
                System.arraycopy(verifierTypes1, 0, verifierTypes10, 0, index);
                String typeName2 = ((LoadableConstant) this.constantEntry).getTypeName();
                if (typeName2.equals("long")) {
                    verifierTypes10[index] = VerifierType.LONG;
                } else if (typeName2.equals("double")) {
                    verifierTypes10[index] = VerifierType.DOUBLE;
                }

                return new StackFrameState(verifierTypes10, verifierTypes, subroutineLocalsBitSet, set1);
            case 178:
                VerifierType[] verifierTypes9 = VerifierType.createArray(index + 1);
                System.arraycopy(verifierTypes1, 0, verifierTypes9, 0, index);
                ResolvedFieldRef resolvedFieldRef = (ResolvedFieldRef) this.constantEntry;
                verifierTypes9[index] = VerifierType.forDescriptor(resolvedFieldRef.getStackFieldType());
                return new StackFrameState(verifierTypes9, verifierTypes, subroutineLocalsBitSet, set1);
            case 179:
                VerifierType[] verifierTypes8 = VerifierType.createArray(index - 1);
                System.arraycopy(verifierTypes1, 0, verifierTypes8, 0, index - 1);
                return new StackFrameState(verifierTypes8, verifierTypes, subroutineLocalsBitSet, set1);
            case 180:
                VerifierType[] verifierTypes7 = VerifierType.createArray(index);
                System.arraycopy(verifierTypes1, 0, verifierTypes7, 0, index - 1);
                ResolvedFieldRef resolvedFieldRef1 = (ResolvedFieldRef) this.constantEntry;
                verifierTypes7[index - 1] = VerifierType.forDescriptor(resolvedFieldRef1.getStackFieldType());
                return new StackFrameState(verifierTypes7, verifierTypes, subroutineLocalsBitSet, set1);
            case 181:
                VerifierType[] verifierTypes6 = VerifierType.createArray(index - 2);
                System.arraycopy(verifierTypes1, 0, verifierTypes6, 0, index - 2);
                if (flag) {
                    ResolvedFieldRef resolvedFieldRef2 = (ResolvedFieldRef) this.constantEntry;
                    if (!StackFrameState.isAssignable(
                            verifierTypes1[index - 1], VerifierType.forDescriptor(resolvedFieldRef2.getStackFieldType()), commonSuperTypeResolver1, text
                    )) {}
                }

                return new StackFrameState(verifierTypes6, verifierTypes, subroutineLocalsBitSet, set1);
            case 182:
            case 185:
                return this.simulateInvoke(verifierTypes1, index, verifierTypes, subroutineLocalsBitSet, set1, true, false, flag, commonSuperTypeResolver1, text);
            case 183:
                return this.simulateInvoke(verifierTypes1, index, verifierTypes, subroutineLocalsBitSet, set1, true, true, flag, commonSuperTypeResolver1, text);
            case 184:
                return this.simulateInvoke(verifierTypes1, index, verifierTypes, subroutineLocalsBitSet, set1, false, false, flag, commonSuperTypeResolver1, text);
            case 186:
                return this.simulateInvokeDynamic(verifierTypes1, index, verifierTypes, subroutineLocalsBitSet, set1, flag, commonSuperTypeResolver1, text);
            case 187:
                VerifierType[] verifierTypes5 = VerifierType.createArray(index + 1);
                System.arraycopy(verifierTypes1, 0, verifierTypes5, 0, index);
                ResolvedClassConstant resolvedClassConstant = (ResolvedClassConstant) this.constantEntry;
                verifierTypes5[index] = VerifierType.resolveType(resolvedClassConstant.getTypeDescriptor(), false, (TypeInstruction) this);
                return new StackFrameState(verifierTypes5, verifierTypes, subroutineLocalsBitSet, set1);
            case 189:
                VerifierType[] verifierTypes4 = VerifierType.createArray(index);
                System.arraycopy(verifierTypes1, 0, verifierTypes4, 0, index - 1);
                ResolvedClassConstant resolvedClassConstant1 = (ResolvedClassConstant) this.constantEntry;
                verifierTypes4[index - 1] = VerifierType.forDescriptor("[" + resolvedClassConstant1.getTypeDescriptor());
                return new StackFrameState(verifierTypes4, verifierTypes, subroutineLocalsBitSet, set1);
            case 192:
                VerifierType[] verifierTypes3 = VerifierType.createArray(index);
                System.arraycopy(verifierTypes1, 0, verifierTypes3, 0, index - 1);
                ResolvedClassConstant resolvedClassConstant2 = (ResolvedClassConstant) this.constantEntry;
                verifierTypes3[index - 1] = VerifierType.forDescriptor(resolvedClassConstant2.getTypeDescriptor());
                return new StackFrameState(verifierTypes3, verifierTypes, subroutineLocalsBitSet, set1);
            case 193:
                VerifierType[] verifierTypes2 = VerifierType.createArray(index);
                System.arraycopy(verifierTypes1, 0, verifierTypes2, 0, index - 1);
                verifierTypes2[index - 1] = VerifierType.INT;
                return new StackFrameState(verifierTypes2, verifierTypes, subroutineLocalsBitSet, set1);
            default:
                ZKMAssert.assertTrue(false, new String[]{"invalid opcode " + this.opcode});
                return null;
        }
    }

    @Override
    public final void replaceIntegerConstant(ConstantInteger constantInteger, ConstantInteger constantInteger1) {
        if (this.constantEntry == constantInteger) {
            this.constantEntry = constantInteger1;
        }
    }

    @Override
    public void replaceLongConstant(ConstantLong constantLong, ConstantLong constantLong1) {
        if (this.constantEntry == constantLong) {
            this.constantEntry = constantLong1;
        }
    }

    @Override
    public final boolean pushesValue() {
        switch (this.opcode) {
            case 19:
            case 20:
            case 178:
            case 180:
            case 187:
            case 189:
            case 193:
            case 197:
                return true;
            case 179:
            case 181:
            case 192:
                return false;
            case 182:
            case 183:
            case 184:
            case 185:
                return ((ResolvedMethodRef) this.constantEntry).getStackReturnType() != null;
            case 186:
                return ((ResolvedInvokeDynamic) this.constantEntry).getStackReturnType() != null;
            default:
                ZKMAssert.assertTrue(false, new String[]{"invalid opcode " + this.opcode});
                return false;
        }
    }

    @Override
    public final boolean canFallThrough() {
        return true;
    }

    @Override
    public final void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        if (this.constantEntry == resolvedClassConstant) {
            this.constantEntry = resolvedClassConstant1;
        }
    }

    @Override
    public int getStackDelta() {
        switch (this.opcode) {
            case 19:
                return 1;
            case 20:
                return 2;
            case 178:
                return ConstantPoolEntry.isWideType(((ResolvedFieldRef) this.constantEntry).getStackFieldType()) ? 2 : 1;
            case 179:
                return ConstantPoolEntry.isWideType(((ResolvedFieldRef) this.constantEntry).getStackFieldType()) ? -2 : -1;
            case 180:
                return (ConstantPoolEntry.isWideType(((ResolvedFieldRef) this.constantEntry).getStackFieldType()) ? 2 : 1) - 1;
            case 181:
                return (ConstantPoolEntry.isWideType(((ResolvedFieldRef) this.constantEntry).getStackFieldType()) ? -2 : -1) - 1;
            case 182:
            case 183:
            case 184:
            case 185:
                return this.getInvokeStackDelta();
            case 186:
                return this.getInvokeDynamicStackDelta();
            case 187:
                return 1;
            case 189:
            case 192:
            case 193:
                return 0;
            default:
                return 0;
        }
    }

    @Override
    public boolean consumesStackSlot(int index, int count) {
        switch (this.opcode) {
            case 19:
            case 20:
            case 178:
            case 187:
                return false;
            case 179:
            case 181:
                return index >= count;
            case 180:
            case 189:
            case 192:
            case 193:
                return index >= count - 1;
            case 182:
            case 183:
            case 184:
            case 185:
                return index >= count - ((ResolvedMethodRef) this.constantEntry).getReturnValueCount();
            case 186:
                return index >= count - ((ResolvedInvokeDynamic) this.constantEntry).getResultValueCount();
            default:
                ZKMAssert.assertTrue(false, new String[]{"invalid opcode " + this.opcode});
                return false;
        }
    }

    @Override
    public boolean collectIntConstant(Object multiMapTable2, Object set, Object methodInfo, Object integer) {
        MethodInfo methodInfo1 = (MethodInfo) methodInfo;
        MultiMapTable multiMapTable = (MultiMapTable) multiMapTable2;
        if (this.opcode == 19 && this.constantEntry instanceof ConstantInteger) {
            ConstantInteger constantInteger = (ConstantInteger) this.constantEntry;
            if (constantInteger.isInProgramPool() && !((Set)set).contains(constantInteger)) {
                multiMapTable.addEntry(methodInfo1.getOwnerProgramClass(), methodInfo1, constantInteger, new RankedValue((Integer) integer, this));
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public int getLength() {
        return 3;
    }

    @Override
    public final void replaceInvokeDynamic(ResolvedInvokeDynamic resolvedInvokeDynamic,
            ResolvedInvokeDynamic resolvedInvokeDynamic1) {
        if (this.constantEntry == resolvedInvokeDynamic) {
            this.constantEntry = resolvedInvokeDynamic1;
        }
    }

    @Override
    public ConstantPoolEntry getConstantPoolEntry() {
        return this.constantEntry;
    }

    @Override
    public boolean collectLongConstant(Object multiMapTable2, Object set, Object methodInfo, Object integer) {
        MethodInfo methodInfo1 = (MethodInfo) methodInfo;
        MultiMapTable multiMapTable = (MultiMapTable) multiMapTable2;
        if (this.opcode == 20 && this.constantEntry instanceof ConstantLong) {
            ConstantLong constantLong = (ConstantLong) this.constantEntry;
            if (constantLong.isInProgramPool() && !((Set)set).contains(constantLong)) {
                multiMapTable.addEntry(methodInfo1.getOwnerProgramClass(), methodInfo1, constantLong, new RankedValue((Integer) integer, this));
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public boolean isFieldAccess() {
        switch (this.opcode) {
            case 178:
            case 179:
            case 180:
            case 181:
                return true;
            default:
                return false;
        }
    }

    @Override
    public final void replaceStringConstant(ResolvedStringConstant resolvedStringConstant,
            ResolvedStringConstant resolvedStringConstant1) {
        if (this.constantEntry == resolvedStringConstant) {
            this.constantEntry = resolvedStringConstant1;
        }
    }

    public int getInvokeDynamicStackDelta() {
        ResolvedNameAndType resolvedNameAndType = ((ResolvedInvokeDynamic) this.constantEntry).getNameAndType();
        String stackReturnType = ConstantPoolEntry.getStackReturnType(resolvedNameAndType);
        int value = 0 + (stackReturnType == null ? 0 : (ConstantPoolEntry.isWideType(stackReturnType) ? 2 : 1));
        Iterator iterator = ConstantPoolEntry.getStackParameterTypes(resolvedNameAndType).iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            value += ConstantPoolEntry.isWideType(text) ? -2 : -1;
        }

        return value;
    }

    @Override
    public boolean requiresTypedValueAt(Object integer, Object verifierType, Object integer2) {
        int index = (Integer) integer;
        int count = (Integer) integer2;
        switch (this.opcode) {
            case 19:
            case 20:
            case 178:
            case 187:
                return false;
            case 179:
            case 181:
                return index >= count;
            case 180:
            case 189:
                return index >= count - 1;
            case 182:
            case 183:
            case 184:
            case 185:
            case 186:
                int bc;
                if (this.opcode == 186) {
                    ResolvedInvokeDynamic resolvedInvokeDynamic = (ResolvedInvokeDynamic) this.constantEntry;
                    bc = resolvedInvokeDynamic.getResultValueCount();
                } else {
                    ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) this.constantEntry;
                    bc = resolvedMethodRef.getReturnValueCount();
                }

                if (index >= count - bc) {
                    return !((VerifierType) verifierType).getDescriptor().equals("Ljava/lang/Object;");
                }

                return false;
            case 192:
            case 193:
                return false;
            default:
                ZKMAssert.assertTrue(false, new String[]{"invalid opcode " + this.opcode});
                return false;
        }
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder(100);
        stringBuilder1.append(stringBuilder);
        stringBuilder1.append(stringBuilder);
        stringBuilder1.append(this.getMnemonic());
        stringBuilder1.append(' ');
        stringBuilder1.append(this.constantEntry.getAbbreviatedValue());
        String descriptionComment = this.getDescriptionComment();
        descriptionComment = Instruction.formatDescription(descriptionComment, this.constantEntry.getAbbreviatedValue());
        if (descriptionComment.length() > 0) {
            stringBuilder1.append('\t');
            stringBuilder1.append(descriptionComment);
        }

        printWriter.println(stringBuilder1);
    }

    public StackFrameState simulateInvokeDynamic(VerifierType[] verifierTypes, int value, VerifierType[] verifierTypes1,
            SubroutineLocalsBitSet subroutineLocalsBitSet, Set set1, boolean flag,
            CommonSuperTypeResolver commonSuperTypeResolver1, String text) throws ZKMException, IOException {
        TruncatedStringDisplay truncatedStringDisplay = new TruncatedStringDisplay(text);
        ResolvedInvokeDynamic resolvedInvokeDynamic = (ResolvedInvokeDynamic) this.constantEntry;
        ResolvedMethodHandleConstant resolvedMethodHandleConstant = resolvedInvokeDynamic.getBootstrapMethodHandle();
        if (!resolvedMethodHandleConstant.getRefKind().equals(MethodHandleRefKind.REF_INVOKE_STATIC)) {
            throw new StackAnalysisException(this.getMnemonic() + " " + resolvedMethodHandleConstant.getRefKind().toString() + " (A)");
        }

        resolvedInvokeDynamic.getBootstrapArguments();
        ResolvedNameAndType resolvedNameAndType = resolvedInvokeDynamic.getNameAndType();
        List list1 = ConstantPoolEntry.getStackParameterTypes(resolvedNameAndType);
        int count = list1.size();
        String stackReturnType = ConstantPoolEntry.getStackReturnType(resolvedNameAndType);
        int bc = stackReturnType == null ? 0 : 1;
        if (flag) {
            for (int i = 0; i < count; i++) {
                VerifierType verifierType = verifierTypes[value - count + i];
                VerifierType verifierType1 = VerifierType.forDescriptor((String) list1.get(i));

                try {
                    if (!StackFrameState.isAssignable(verifierType, verifierType1, commonSuperTypeResolver1, text)) {
                        throw new StackAnalysisException(
                                "Type mismatch at dynamic method invocation : "
                                        + verifierType.getDescriptor()
                                        + " not assignment compatible with "
                                        + verifierType1.getDescriptor()
                                        + " :  parameter "
                                        + i
                                        + " calling "
                                        + resolvedNameAndType.getDisplayString()
                                        + " while "
                                        + truncatedStringDisplay
                        );
                    }
                } catch (ClassFileLoadException classFileLoadException) {}
            }
        }

        int be = value - count + bc;
        if (be - bc < 0) {
            throw new StackAnalysisException("Stack underflow in dynamic method invocation : " + be + " while " + truncatedStringDisplay);
        }

        VerifierType[] verifierTypes2 = VerifierType.createArray(be);
        System.arraycopy(verifierTypes, 0, verifierTypes2, 0, be - bc);
        if (bc == 1) {
            verifierTypes2[verifierTypes2.length - 1] = VerifierType.forDescriptor(stackReturnType);
        }

        return new StackFrameState(verifierTypes2, verifierTypes1, subroutineLocalsBitSet, set1);
    }

    private StackFrameState simulateInvoke(VerifierType[] verifierTypes, int value, VerifierType[] verifierTypes1,
            SubroutineLocalsBitSet subroutineLocalsBitSet, Set set1, boolean flag, boolean flag2, boolean flag3,
            CommonSuperTypeResolver commonSuperTypeResolver1, String text) throws ZKMException, IOException {
        TruncatedStringDisplay truncatedStringDisplay = new TruncatedStringDisplay(text);
        ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) this.constantEntry;
        List list1 = resolvedMethodRef.getStackParameterTypes();
        int count = list1.size();
        String stackReturnType = resolvedMethodRef.getStackReturnType();
        int bc = stackReturnType == null ? 0 : 1;
        if (flag3) {
            for (int i = 0; i < count; i++) {
                VerifierType verifierType = verifierTypes[value - count + i];
                VerifierType verifierType1 = VerifierType.forDescriptor((String) list1.get(i));

                try {
                    if (!StackFrameState.isAssignable(verifierType, verifierType1, commonSuperTypeResolver1, text)) {
                        throw new StackAnalysisException(
                                "Type mismatch at method invocation : "
                                        + verifierType.getDescriptor()
                                        + " not assignment compatible with "
                                        + verifierType1.getDescriptor()
                                        + " :  parameter "
                                        + i
                                        + " calling "
                                        + resolvedMethodRef.getDisplayString()
                                        + " in class "
                                        + resolvedMethodRef.getOwnerFilePath()
                                        + " while "
                                        + truncatedStringDisplay
                        );
                    }
                } catch (ClassFileLoadException classFileLoadException) {}
            }
        }

        int bg = value - count - (flag ? 1 : 0) + bc;
        if (bg - bc < 0) {
            throw new StackAnalysisException("Stack underflow : " + bg + " in class " + resolvedMethodRef.getOwnerFilePath() + " while " + truncatedStringDisplay);
        }

        VerifierType[] verifierTypes3 = VerifierType.createArray(bg);
        System.arraycopy(verifierTypes, 0, verifierTypes3, 0, bg - bc);
        if (bc == 1) {
            verifierTypes3[verifierTypes3.length - 1] = VerifierType.forDescriptor(stackReturnType);
        }

        if (flag2 && resolvedMethodRef.isConstructor()) {
            VerifierType verifierType3 = verifierTypes[value - count - 1];
            VerifierType verifierType2 = verifierType3.createCopy();
            int be = verifierTypes1.length;
            VerifierType[] verifierTypes2 = VerifierType.createArray(be);
            System.arraycopy(verifierTypes1, 0, verifierTypes2, 0, be);

            for (int i = 0; i < bg; i++) {
                if (verifierTypes3[i] == verifierType3) {
                    verifierTypes3[i] = verifierType2;
                }
            }

            for (int i = 0; i < be; i++) {
                if (verifierTypes2[i] == verifierType3) {
                    verifierTypes2[i] = verifierType2;
                }
            }

            return new StackFrameState(verifierTypes3, verifierTypes2, subroutineLocalsBitSet, set1);
        }
        return new StackFrameState(verifierTypes3, verifierTypes1, subroutineLocalsBitSet, set1);
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public boolean isLongConstantLoad() {
        return this.opcode == 20 && this.constantEntry instanceof ConstantLong;
    }

    public int getInvokeStackDelta() {
        ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) this.constantEntry;
        int value = 0;
        if (this.opcode != 184) {
            value += -1;
        }

        String stackReturnType = resolvedMethodRef.getStackReturnType();
        value += stackReturnType == null ? 0 : (ConstantPoolEntry.isWideType(stackReturnType) ? 2 : 1);
        Iterator iterator = resolvedMethodRef.getStackParameterTypes().iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            value += ConstantPoolEntry.isWideType(text) ? -2 : -1;
        }

        return value;
    }

    @Override
    public boolean pushesWithoutPopping() {
        switch (this.opcode) {
            case 19:
            case 20:
            case 178:
            case 187:
                return true;
            case 179:
            case 180:
            case 181:
            case 182:
            case 183:
            case 185:
            case 186:
            case 189:
            case 192:
            case 193:
            case 197:
                return false;
            case 184:
                ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) this.constantEntry;
                return resolvedMethodRef.getStackReturnType() != null && resolvedMethodRef.getStackParameterTypes().size() == 0;
            default:
                ZKMAssert.assertTrue(false, new String[]{"invalid opcode " + this.opcode});
                return false;
        }
    }

    @Override
    public boolean collectStringConstant(MultiMapTable multiMapTable, Set set1, MethodInfo methodInfo1, int value) {
        if (this.opcode == 19 && this.constantEntry instanceof ResolvedStringConstant) {
            ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) this.constantEntry;
            if (resolvedStringConstant.getValueUtf8().getLength() >= 2 && resolvedStringConstant.isFromClassFile() && !set1.contains(resolvedStringConstant)) {
                multiMapTable.addEntry(methodInfo1.getOwnerProgramClass(), methodInfo1, resolvedStringConstant, new RankedValue(value, this));
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        super.writeTo(dataOutputStream);
        ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.constantEntry);
        if (constantPoolEntry != null) {
            dataOutputStream.writeShort(constantPoolEntry.getIndex());
        } else {
            dataOutputStream.writeShort(this.constantEntry.getIndex());
        }
    }

    @Override
    public boolean loadsConstantInteger() {
        return this.opcode == 19 && this.constantEntry instanceof ConstantInteger;
    }
}
