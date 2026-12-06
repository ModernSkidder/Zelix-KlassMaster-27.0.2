package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMAssert;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ObjectVerificationType extends VerificationTypeInfo implements ClassConstantReplaceable {
    private ResolvedClassConstant classConstant;

    public ObjectVerificationType(ClassFileComponent classFileComponent, String text, ConstantPool constantPool1,
            Set set1, List list1) {
        super(classFileComponent, 7);
        String text2;
        if (text.startsWith("L") && text.endsWith(";")) {
            text2 = text.substring(1, text.length() - 1);
        } else {
            text2 = text;
        }

        ResolvedClassConstant resolvedClassConstant = ResolvedClassConstant.findByName(text2, set1);
        if (resolvedClassConstant == null) {
            this.classConstant = constantPool1.getOrCreateClassConstant(text2, list1);
        } else {
            this.classConstant = resolvedClassConstant;
            set1.remove(resolvedClassConstant);
        }
    }

    public ObjectVerificationType(ClassFileComponent classFileComponent, int value, int value2,
            ListMultimap listMultimap, PrintWriter printWriter) {
        super(classFileComponent, value);
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value2);
        if (constantPoolEntry instanceof ResolvedClassConstant) {
            this.classConstant = (ResolvedClassConstant) constantPoolEntry;
            listMultimap.addValue(this.classConstant, this);
        } else {
            this.valid = false;
            printWriter.println("ERROR: " + this.getLocationName() + " : " + "Invalid StackMap attribute" + " (C)");
        }
    }

    public static VerificationTypeInfo getOrCreateCached(AbstractStackMapAttribute abstractStackMapAttribute,
            String text, ConstantPool constantPool1, Set set1, List list1, Map map1) {
        ObjectVerificationType objectVerificationType;
        if (map1.containsKey(text)) {
            objectVerificationType = (ObjectVerificationType) map1.get(text);
        } else {
            objectVerificationType = new ObjectVerificationType(abstractStackMapAttribute, text, constantPool1, set1, list1);
            map1.put(text, objectVerificationType);
        }

        return objectVerificationType;
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.classConstant.registerUsage(usedConstantsCollector, this, this.getParent());
    }

    @Override
    public boolean isSameType(VerificationTypeInfo verificationTypeInfo) {
        if (this.tag == verificationTypeInfo.tag) {
            ObjectVerificationType objectVerificationType1 = (ObjectVerificationType) verificationTypeInfo;
            return this.classConstant.getClassName().equals(objectVerificationType1.classConstant.getClassName());
        }
        return false;
    }

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        if (this.classConstant == resolvedClassConstant) {
            this.classConstant = resolvedClassConstant1;
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        if (!this.valid) {
            ZKMAssert.assertTrue(false, new String[]{"Invalid StackMap Entry in " + this.getDottedClassName()});
        }

        dataOutputStream.writeByte(this.tag);
        if (map1 != null) {
            ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.classConstant);
            if (constantPoolEntry != null) {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
            } else {
                dataOutputStream.writeShort(this.classConstant.getIndex());
            }
        } else {
            dataOutputStream.writeShort(this.classConstant.getIndex());
        }
    }
}
