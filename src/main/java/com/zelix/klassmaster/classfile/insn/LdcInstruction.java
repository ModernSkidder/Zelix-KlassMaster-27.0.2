package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.MultiMapTable;
import com.zelix.klassmaster.util.RankedValue;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.Set;

public class LdcInstruction extends Instruction
        implements ConstantPoolOperand, StringConstantReplaceable, ClassConstantReplaceable, ConstantIntegerReplacer {
    private ConstantPoolEntry constant;

    public LdcInstruction(ClassFileInputStream classFileInputStream, ConstantPoolProvider constantPoolProvider,
            ListMultimap listMultimap, ListMultimap listMultimap1, ListMultimap listMultimap2) throws IOException {
        super(18);
        int value = classFileInputStream.read();
        this.constant = constantPoolProvider.getConstantPoolEntry(value);
        if (this.constant instanceof ResolvedStringConstant) {
            listMultimap.addValue((ResolvedStringConstant) this.constant, this);
        } else if (this.constant instanceof ConstantInteger) {
            listMultimap1.addValue((ConstantInteger) this.constant, this);
        } else if (this.constant instanceof ResolvedClassConstant) {
            listMultimap2.addValue((ResolvedClassConstant) this.constant, this);
        }
    }

    public LdcInstruction(ConstantPoolEntry constantPoolEntry) {
        super(18);
        this.constant = constantPoolEntry;
    }

    @Override
    public final boolean consumesStackSlot(int value, int value2) {
        return false;
    }

    @Override
    public ConstantPoolEntry getConstantPoolEntry() {
        return this.constant;
    }

    @Override
    public void replaceIntegerConstant(ConstantInteger constantInteger, ConstantInteger constantInteger1) {
        if (this.constant == constantInteger) {
            this.constant = constantInteger1;
        }
    }

    @Override
    public String toAssembly() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.getMnemonic());
        stringBuilder.append(' ');
        stringBuilder.append(this.constant.getAbbreviatedValue());
        return stringBuilder.toString();
    }

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        if (this.constant == resolvedClassConstant) {
            this.constant = resolvedClassConstant1;
        }
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getStack();
        int index = verifierTypes.length;
        VerifierType[] verifierTypes1 = VerifierType.createArray(index + 1);
        VerifierType[] verifierTypes2 = stackFrameState.getLocals();
        System.arraycopy(verifierTypes, 0, verifierTypes1, 0, index);
        if (this.constant instanceof LoadableConstant) {
            String typeName = ((LoadableConstant) this.constant).getTypeName();
            if (typeName.equals("integer")) {
                verifierTypes1[index] = VerifierType.INT;
            } else if (typeName.equals("string")) {
                verifierTypes1[index] = VerifierType.STRING;
            } else if (typeName.equals("float")) {
                verifierTypes1[index] = VerifierType.FLOAT;
            }
        } else if (this.constant instanceof ResolvedClassConstant) {
            verifierTypes1[index] = VerifierType.CLASS;
        } else if (this.constant instanceof ResolvedMethodType) {
            verifierTypes1 = VerifierType.createArray(index + 1);
            System.arraycopy(verifierTypes, 0, verifierTypes1, 0, index);
            verifierTypes1[index] = VerifierType.forDescriptor("Ljava/lang/invoke/MethodType;");
        } else if (this.constant instanceof ResolvedMethodHandleConstant) {
            verifierTypes1 = VerifierType.createArray(index + 1);
            System.arraycopy(verifierTypes, 0, verifierTypes1, 0, index);
            verifierTypes1[index] = VerifierType.forDescriptor("Ljava/lang/invoke/MethodHandle;");
        } else if (this.constant instanceof ResolvedConstantDynamic) {
            verifierTypes1 = VerifierType.createArray(index + 1);
            System.arraycopy(verifierTypes, 0, verifierTypes1, 0, index);
            ResolvedConstantDynamic resolvedConstantDynamic = (ResolvedConstantDynamic) this.constant;
            String stackReturnType = resolvedConstantDynamic.getStackReturnType();
            verifierTypes1[index] = VerifierType.forDescriptor(stackReturnType);
        }

        return new StackFrameState(verifierTypes1, verifierTypes2, stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors());
    }

    @Override
    public int getStackDelta() {
        return 1;
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder(100);
        String mnemonic = this.getMnemonic();
        stringBuilder1.append(mnemonic + " " + this.constant.getAbbreviatedValue());
        String descriptionComment = Instruction.getDescriptionComment(this.opcode);
        descriptionComment = Instruction.formatDescription(descriptionComment, this.constant.getAbbreviatedValue());
        if (descriptionComment.length() > 0) {
            stringBuilder1.append("\t" + descriptionComment);
        }

        printWriter.println(stringBuilder.toString() + stringBuilder.toString() + stringBuilder1);
    }

    @Override
    public boolean isIntConstantLdc() {
        return this.constant instanceof ConstantInteger;
    }

    @Override
    public boolean pushesWithoutPopping() {
        return true;
    }

    @Override
    public final boolean canFallThrough() {
        return true;
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        super.writeTo(dataOutputStream);
        ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.constant);
        if (constantPoolEntry != null) {
            dataOutputStream.writeByte(constantPoolEntry.getIndex());
        } else {
            dataOutputStream.writeByte(this.constant.getIndex());
        }
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public void replaceStringConstant(ResolvedStringConstant resolvedStringConstant,
            ResolvedStringConstant resolvedStringConstant1) {
        if (this.constant == resolvedStringConstant) {
            this.constant = resolvedStringConstant1;
        }
    }

    @Override
    public int getLength() {
        return 2;
    }

    @Override
    public boolean collectStringConstant(MultiMapTable multiMapTable, Set set1, MethodInfo methodInfo1, int value) {
        if (this.constant instanceof ResolvedStringConstant) {
            ResolvedStringConstant resolvedStringConstant = (ResolvedStringConstant) this.constant;
            if (resolvedStringConstant.getValueUtf8().getLength() >= 2 && resolvedStringConstant.isFromClassFile() && !set1.contains(resolvedStringConstant)) {
                multiMapTable.addEntry(methodInfo1.getOwnerProgramClass(), methodInfo1, resolvedStringConstant, new RankedValue(value, this));
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public boolean collectIntConstant(Object multiMapTable2, Object set, Object methodInfo, Object integer) {
        MultiMapTable multiMapTable = (MultiMapTable) multiMapTable2;
        MethodInfo methodInfo1 = (MethodInfo) methodInfo;
        if (this.constant instanceof ConstantInteger) {
            ConstantInteger constantInteger = (ConstantInteger) this.constant;
            if (constantInteger.isInProgramPool() && !((Set)set).contains(constantInteger)) {
                multiMapTable.addEntry(methodInfo1.getOwnerProgramClass(), methodInfo1, constantInteger, new RankedValue((Integer) integer, this));
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public final boolean requiresTypedValueAt(Object context, Object context2, Object context3) {
        return false;
    }

    @Override
    public Instruction adjustLdcWidth(Map map1) {
        ConstantPoolEntry constantPoolEntry1 = (ConstantPoolEntry) ZKMUtils.mapOrSelf(this.constant, map1);
        ConstantPoolEntry constantPoolEntry;
        if (constantPoolEntry1 != null) {
            constantPoolEntry = constantPoolEntry1;
        } else {
            constantPoolEntry = this.constant;
        }

        return constantPoolEntry.getIndex() > 255 ? new ConstantRefInstruction(19, this.constant) : null;
    }

    @Override
    public boolean pushesValue() {
        return true;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeByte(this.constant.getIndex());
    }

    @Override
    public boolean loadsConstantInteger() {
        return this.constant instanceof ConstantInteger;
    }

    @Override
    public boolean isStringConstantLoad() {
        return this.constant instanceof ResolvedStringConstant;
    }
}
