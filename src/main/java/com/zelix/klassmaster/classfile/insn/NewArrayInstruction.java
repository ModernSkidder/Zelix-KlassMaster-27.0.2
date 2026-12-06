package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

public class NewArrayInstruction extends Instruction {
    public static String[] typeNamesByCode = new String[12];
    public static Map typeCodesByDescriptor = ZKMUtils.createHashMap();

    static {
        typeNamesByCode[4] = "boolean";
        typeNamesByCode[5] = "char";
        typeNamesByCode[6] = "float";
        typeNamesByCode[7] = "double";
        typeNamesByCode[8] = "byte";
        typeNamesByCode[9] = "short";
        typeNamesByCode[10] = "int";
        typeNamesByCode[11] = "long";
        typeCodesByDescriptor.put("Z", 4);
        typeCodesByDescriptor.put("C", 5);
        typeCodesByDescriptor.put("F", 6);
        typeCodesByDescriptor.put("D", 7);
        typeCodesByDescriptor.put("B", 8);
        typeCodesByDescriptor.put("S", 9);
        typeCodesByDescriptor.put("I", 10);
        typeCodesByDescriptor.put("J", 11);
    }

    public int arrayTypeCode;

    public NewArrayInstruction(ClassFileInputStream classFileInputStream) throws IOException {
        super(188);
        this.arrayTypeCode = classFileInputStream.read();
    }

    public NewArrayInstruction(String text) {
        super(188);
        this.arrayTypeCode = (Integer) typeCodesByDescriptor.get(text);
    }

    public NewArrayInstruction(int arrayTypeCode) {
        super(188);
        this.arrayTypeCode = arrayTypeCode;
    }

    @Override
    public boolean pushesWideValue() {
        return false;
    }

    @Override
    public final boolean canFallThrough() {
        return true;
    }

    @Override
    public String toAssembly() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.getMnemonic());
        stringBuilder.append(' ');
        stringBuilder.append(typeNamesByCode[this.arrayTypeCode]);
        return stringBuilder.toString();
    }

    @Override
    public StackFrameState computeFrameAfter(StackFrameState stackFrameState, Object context, Object context2,
            Object context3) throws ZKMException, IOException {
        VerifierType[] verifierTypes = stackFrameState.getStack();
        VerifierType[] verifierTypes1 = stackFrameState.getLocals();
        int value = verifierTypes.length;
        VerifierType[] verifierTypes2 = VerifierType.createArray(value);
        System.arraycopy(verifierTypes, 0, verifierTypes2, 0, value - 1);
        switch (this.arrayTypeCode) {
            case 4:
                verifierTypes2[value - 1] = VerifierType.BOOLEAN_ARRAY;
                break;
            case 5:
                verifierTypes2[value - 1] = VerifierType.CHAR_ARRAY;
                break;
            case 6:
                verifierTypes2[value - 1] = VerifierType.FLOAT_ARRAY;
                break;
            case 7:
                verifierTypes2[value - 1] = VerifierType.DOUBLE_ARRAY;
                break;
            case 8:
                verifierTypes2[value - 1] = VerifierType.BYTE_ARRAY;
                break;
            case 9:
                verifierTypes2[value - 1] = VerifierType.SHORT_ARRAY;
                break;
            case 10:
                verifierTypes2[value - 1] = VerifierType.INT_ARRAY;
                break;
            case 11:
                verifierTypes2[value - 1] = VerifierType.LONG_ARRAY;
                break;
            default:
                Integer integer = this.arrayTypeCode;
                ZKMAssert.assertTrueWithCode(integer);
        }

        return new StackFrameState(verifierTypes2, verifierTypes1, stackFrameState.getSubroutineLocals(), stackFrameState.getHeldMonitors());
    }

    @Override
    public void printDisassembly(PrintWriter printWriter, StringBuilder stringBuilder) throws UnknownOpcodeException {
        StringBuilder stringBuilder1 = new StringBuilder(100);
        String mnemonic = this.getMnemonic();
        stringBuilder1.append(mnemonic + " " + this.arrayTypeCode);
        String text = typeNamesByCode[this.arrayTypeCode];
        String descriptionComment = this.getDescriptionComment();
        descriptionComment = Instruction.formatDescription(descriptionComment, text);
        if (descriptionComment.length() > 0) {
            stringBuilder1.append("\t" + descriptionComment);
        }

        printWriter.println(stringBuilder.toString() + stringBuilder.toString() + stringBuilder1);
    }

    @Override
    public final boolean requiresTypedValueAt(Object integer, Object context, Object integer2) {
        int value = (Integer) integer2;
        return (Integer) integer == value - 1;
    }

    @Override
    public final boolean consumesStackSlot(int value, int value2) {
        return value == value2 - 1;
    }

    @Override
    public boolean pushesWithoutPopping() {
        return false;
    }

    @Override
    public int getLength() {
        return 2;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        super.writeTo(dataOutputStream);
        dataOutputStream.writeByte(this.arrayTypeCode);
    }

    @Override
    public int getStackDelta() {
        return 0;
    }

    @Override
    public final boolean isExit() {
        return false;
    }

    @Override
    public boolean pushesValue() {
        return true;
    }
}
