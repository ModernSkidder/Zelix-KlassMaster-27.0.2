package com.zelix.klassmaster.classfile.insn;

import com.zelix.klassmaster.classfile.constpool.ConstantPool;
import com.zelix.klassmaster.classfile.constpool.ResolvedClassConstant;
import com.zelix.klassmaster.classfile.constpool.ResolvedMethodRefConstant;
import com.zelix.klassmaster.classfile.hierarchy.ClassMemberLookup;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.List;

public class PrimitiveBoxingGenerator {
    private PrimitiveBoxingGenerator() {}

    public static int boxFloatOnStack(List list1, boolean flag, List list2, ConstantPool constantPool1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1) throws ZKMException, IOException {
        byte value;
        if (flag) {
            value = 1;
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Float", "valueOf", "(F)Ljava/lang/Float;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            value = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Float", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(90));
            list1.add(SimpleInstruction.forOpcode(95));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Float", "<init>", "(F)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return value;
    }

    public static int boxByteLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1,
            ClassResolver classResolver1) throws ZKMException, IOException {
        byte value2;
        if (flag) {
            list1.add(Instruction.createIntLoad(value, localVariableList1, 4));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Byte", "valueOf", "(B)Ljava/lang/Byte;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
            value2 = 2;
        } else {
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Byte", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createIntLoad(value, localVariableList1, 4));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Byte", "<init>", "(B)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
            value2 = 4;
        }

        return value2;
    }

    public static int boxBooleanOnStack(List list1, boolean flag, List list2, ConstantPool constantPool1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1) throws ZKMException, IOException {
        byte value;
        if (flag) {
            value = 1;
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Boolean", "valueOf", "(Z)Ljava/lang/Boolean;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            value = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Boolean", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(90));
            list1.add(SimpleInstruction.forOpcode(95));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Boolean", "<init>", "(Z)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return value;
    }

    public static int boxLongOnStack(List list1, boolean flag, List list2, ConstantPool constantPool1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1) throws ZKMException, IOException {
        byte value;
        if (flag) {
            value = 1;
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Long", "valueOf", "(J)Ljava/lang/Long;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            value = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Long", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(91));
            list1.add(SimpleInstruction.forOpcode(91));
            list1.add(SimpleInstruction.forOpcode(87));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Long", "<init>", "(J)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return value;
    }

    public static int boxDoubleLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            int value2) throws ZKMException, IOException {
        byte bc;
        if (flag) {
            bc = 2;
            list1.add(Instruction.createDoubleLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Double", "valueOf", "(D)Ljava/lang/Double;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Double", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createDoubleLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Double", "<init>", "(D)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
            bc = 4;
        }

        return bc;
    }

    public static int boxCharLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1,
            ClassResolver classResolver1) throws ZKMException, IOException {
        byte value2;
        if (flag) {
            list1.add(Instruction.createIntLoad(value, localVariableList1, 4));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Character", "valueOf", "(C)Ljava/lang/Character;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
            value2 = 2;
        } else {
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Character", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createIntLoad(value, localVariableList1, 4));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Character", "<init>", "(C)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
            value2 = 4;
        }

        return value2;
    }

    public static int boxIntOnStack(List list1, boolean flag, List list2, ConstantPool constantPool1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1) throws ZKMException, IOException {
        byte value;
        if (flag) {
            value = 1;
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            value = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Integer", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(90));
            list1.add(SimpleInstruction.forOpcode(95));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Integer", "<init>", "(I)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return value;
    }

    public static int boxBooleanLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            int value2) throws ZKMException, IOException {
        byte bc;
        if (flag) {
            list1.add(Instruction.createIntLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Boolean", "valueOf", "(Z)Ljava/lang/Boolean;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
            bc = 2;
        } else {
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Boolean", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createIntLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Boolean", "<init>", "(Z)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
            bc = 4;
        }

        return bc;
    }

    public static int boxIntLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1, List list2,
            ConstantPool constantPool1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            int value2) throws ZKMException, IOException {
        byte bc;
        if (flag) {
            bc = 2;
            list1.add(Instruction.createIntLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            bc = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Integer", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createIntLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Integer", "<init>", "(I)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return bc;
    }

    public static int boxFloatLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            int value2) throws ZKMException, IOException {
        byte bc;
        if (flag) {
            bc = 2;
            list1.add(Instruction.createFloatLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Float", "valueOf", "(F)Ljava/lang/Float;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            bc = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Float", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createFloatLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Float", "<init>", "(F)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return bc;
    }

    public static int boxShortLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1,
            ClassResolver classResolver1) throws ZKMException, IOException {
        byte value2;
        if (flag) {
            list1.add(Instruction.createIntLoad(value, localVariableList1, 4));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Short", "valueOf", "(S)Ljava/lang/Short;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
            value2 = 2;
        } else {
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Short", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createIntLoad(value, localVariableList1, 4));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Short", "<init>", "(S)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
            value2 = 4;
        }

        return value2;
    }

    public static int boxLongLocal(int value, List list1, boolean flag, LocalVariableList localVariableList1,
            List list2, ConstantPool constantPool1, ClassMemberLookup classMemberLookup1, ClassResolver classResolver1,
            int value2) throws ZKMException, IOException {
        byte bc;
        if (flag) {
            bc = 2;
            list1.add(Instruction.createLongLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Long", "valueOf", "(J)Ljava/lang/Long;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Long", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(89));
            list1.add(Instruction.createLongLoad(value, localVariableList1, value2));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Long", "<init>", "(J)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
            bc = 4;
        }

        return bc;
    }

    public static int boxDoubleOnStack(List list1, boolean flag, List list2, ConstantPool constantPool1,
            ClassMemberLookup classMemberLookup1, ClassResolver classResolver1) throws ZKMException, IOException {
        byte value;
        if (flag) {
            value = 1;
            ResolvedMethodRefConstant resolvedMethodRefConstant = constantPool1.getOrAddMethodRef(
                    "java/lang/Double", "valueOf", "(D)Ljava/lang/Double;", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(184, resolvedMethodRefConstant));
        } else {
            value = 4;
            ResolvedClassConstant resolvedClassConstant = constantPool1.getOrCreateClassConstant("java/lang/Double", list2);
            list1.add(new TypeInstruction(resolvedClassConstant));
            list1.add(SimpleInstruction.forOpcode(91));
            list1.add(SimpleInstruction.forOpcode(91));
            list1.add(SimpleInstruction.forOpcode(87));
            ResolvedMethodRefConstant resolvedMethodRefConstant1 = constantPool1.getOrAddMethodRef(
                    "java/lang/Double", "<init>", "(D)V", list2, classMemberLookup1, classResolver1
            );
            list1.add(new ConstantRefInstruction(183, resolvedMethodRefConstant1));
        }

        return value;
    }
}
