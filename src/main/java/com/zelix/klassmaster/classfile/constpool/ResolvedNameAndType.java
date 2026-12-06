package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResolvedNameAndType extends ConstantPoolEntry
        implements ConstantReferenceVisitable, Utf8ConstantReplaceable, ConstantKeyProvider {
    public static final ConstantPoolTag TAG = ConstantPoolTag.NAME_AND_TYPE;
    public ConstantUtf8 nameUtf8;
    public ConstantUtf8 descriptorUtf8;

    public ResolvedNameAndType(ConstantNameAndType constantNameAndType, ConstantUtf8 constantUtf8,
            ConstantUtf8 constantUtf81) {
        super(constantNameAndType.index, constantNameAndType.constantPool);
        this.nameUtf8 = constantUtf8;
        this.descriptorUtf8 = constantUtf81;
    }

    public ResolvedNameAndType(int value, AbstractConstantPool abstractConstantPool, ConstantUtf8 constantUtf8,
            ConstantUtf8 constantUtf81, ListMultimap listMultimap) {
        super(value, abstractConstantPool);
        this.nameUtf8 = constantUtf8;
        this.descriptorUtf8 = constantUtf81;
        if (listMultimap != null) {
            listMultimap.addValue(constantUtf8, this);
            listMultimap.addValue(constantUtf81, this);
        }
    }

    public ConstantUtf8 getDescriptorUtf8() {
        return this.descriptorUtf8;
    }

    public List getDescriptorClasses() {
        return ConstantPoolEntry.getReferencedClasses(this.getDescriptor());
    }

    public ConstantUtf8 getNameUtf8() {
        return this.nameUtf8;
    }

    @Override
    public void writeRemappedTo(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(this.nameUtf8);
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.nameUtf8.getIndex());
        }

        ConstantUtf8 constantUtf81 = (ConstantUtf8) map1.get(this.descriptorUtf8);
        if (constantUtf81 != null) {
            dataOutputStream.writeShort(constantUtf81.getIndex());
        } else {
            dataOutputStream.writeShort(this.descriptorUtf8.getIndex());
        }
    }

    public String getName() {
        return this.nameUtf8.getValue();
    }

    public final void setName(String value) {
        this.nameUtf8.setValue(value);
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    @Override
    public String getValueString() {
        String valueString = this.descriptorUtf8.getValueString();
        String valueString2 = this.nameUtf8.getValueString();
        String text = ConstantPoolEntry.descriptorToJavaType(valueString) + " " + valueString2;
        if (valueString.indexOf(40) == 0) {
            text = text + "(";
            List list1 = ConstantPoolEntry.getParameterTypes(valueString);

            for (int i = 0; i < list1.size(); i++) {
                text = text + ConstantPoolEntry.descriptorToJavaType((String) list1.get(i)) + (i < list1.size() - 1 ? ", " : "");
            }

            text = text + ")";
        }

        return text;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.nameUtf8 == constantUtf8) {
            this.nameUtf8 = constantUtf81;
        } else if (this.descriptorUtf8 == constantUtf8) {
            this.descriptorUtf8 = constantUtf81;
        }
    }

    public List getDescriptorProgramClasses() {
        return ConstantPoolEntry.getReferencedProgramClasses(this.getDescriptor());
    }

    @Override
    public String getConstantKey() {
        return this.nameUtf8.getValueString() + '~' + this.descriptorUtf8.getValueString();
    }

    @Override
    public String getDisplayString() {
        String valueString = this.nameUtf8.getValueString();
        String valueString2 = this.descriptorUtf8.getValueString();
        String text = valueString;
        if (valueString2.indexOf(40) == 0) {
            text = text + "(";
            List list1 = ConstantPoolEntry.getParameterTypes(valueString2);

            for (int i = 0; i < list1.size(); i++) {
                text = text + ConstantPoolEntry.descriptorToJavaType((String) list1.get(i)) + (i < list1.size() - 1 ? ", " : "");
            }

            text = text + ")";
        }

        return text;
    }

    public String getDescriptor() {
        return this.descriptorUtf8.getValue();
    }

    public final void setDescriptor(String value) {
        this.descriptorUtf8.setValue(value);
    }

    public void remapDescriptor(HashMap hashMap) {
        String value = this.descriptorUtf8.getValue();
        String value2 = ConstantPoolEntry.remapDescriptorClassNames(value, hashMap);
        if (value2 != value) {
            this.descriptorUtf8.setValue(value2);
        }
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeShort(this.nameUtf8.getIndex());
        dataOutputStream.writeShort(this.descriptorUtf8.getIndex());
    }
}
