package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ResolvedClassConstant extends ClassConstantBase
        implements ConstantReferenceVisitable, Utf8ConstantReplaceable {
    public static final ConstantPoolTag TAG = ConstantPoolTag.CLASS;
    public ConstantUtf8 nameUtf8;

    public ResolvedClassConstant(AbstractConstantPool abstractConstantPool, ConstantUtf8 constantUtf8) {
        this(0, abstractConstantPool, constantUtf8, null);
    }

    public ResolvedClassConstant(ConstantClass constantClass, ConstantUtf8 constantUtf8, ListMultimap listMultimap) {
        super(constantClass.index, constantClass.constantPool);
        this.nameUtf8 = constantUtf8;
        listMultimap.addValue(constantUtf8, this);
    }

    public ResolvedClassConstant(int value, AbstractConstantPool abstractConstantPool, ConstantUtf8 constantUtf8,
            ListMultimap listMultimap) {
        super(0, abstractConstantPool);
        this.nameUtf8 = constantUtf8;
    }

    private static String toTypeDescriptor(String text) {
        if (text.endsWith(";")) {
            return text;
        }

        int index = 0;

        while (text.charAt(index) == '[') {
            index++;
        }

        String text2 = text.substring(0, index);
        if (index == text.length() - 1) {
            if (index > 0) {
                switch (text.charAt(index)) {
                    case 'B':
                    case 'C':
                    case 'D':
                    case 'F':
                    case 'I':
                    case 'J':
                    case 'S':
                    case 'Z':
                        return text;
                    case 'E':
                    case 'G':
                    case 'H':
                    case 'K':
                    case 'L':
                    case 'M':
                    case 'N':
                    case 'O':
                    case 'P':
                    case 'Q':
                    case 'R':
                    case 'T':
                    case 'U':
                    case 'V':
                    case 'W':
                    case 'X':
                    case 'Y':
                    default:
                        return text2 + "L" + text.charAt(index) + ";";
                }
            } else {
                return text2 + "L" + text + ";";
            }
        } else {
            return text2 + "L" + text.substring(index) + ";";
        }
    }

    public static ResolvedClassConstant findByName(String text, Collection collection1) {
        Iterator iterator = collection1.iterator();

        while (iterator.hasNext()) {
            ResolvedClassConstant resolvedClassConstant = (ResolvedClassConstant) iterator.next();
            if (resolvedClassConstant.getClassName().equals(text)) {
                return resolvedClassConstant;
            }
        }

        return null;
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    public String getTypeDescriptor() {
        return toTypeDescriptor(this.nameUtf8.getValue());
    }

    public ClassFileBase lookupClass() {
        String text = ClassFileBase.descriptorToClassName(this.getClassName());
        return text != null ? ClassHierarchyNode.findClassFile(text) : null;
    }

    @Override
    public String getValueString() {
        return this.getDottedClassName();
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeShort(this.nameUtf8.getIndex());
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.nameUtf8 == constantUtf8) {
            this.nameUtf8 = constantUtf81;
        }
    }

    @Override
    public String getClassName() {
        String value = this.nameUtf8.getValue();
        if (value.indexOf(46) != -1) {
            value = value.replace('.', '/');
        }

        return value;
    }

    @Override
    public void setClassName(String value) {
        this.nameUtf8.setValue(value);
    }

    @Override
    public String getDottedClassName() {
        return this.nameUtf8.getValue().replace('/', '.');
    }

    public boolean hasName(String text) {
        return this.getClassName().equals(text);
    }

    public void remapName(HashMap hashMap) {
        if (this.constantPool.getThisClassConstant() != this) {
            String value = this.nameUtf8.getValue();
            String value2 = (String) hashMap.get(value);
            if (value2 != null && !value2.equals(value)) {
                this.nameUtf8.setValue(value2);
            } else {
                value2 = ConstantPoolEntry.remapDescriptorClassNames(value, hashMap);
                if (!value.equals(value2)) {
                    this.nameUtf8.setValue(value2);
                }
            }
        }
    }

    public ConstantUtf8 getNameUtf8() {
        return this.nameUtf8;
    }

    public ProgramClass findProgramClass() {
        String text = ClassFileBase.descriptorToClassName(this.getClassName());
        return text != null ? ClassHierarchyNode.findProgramClass(text) : null;
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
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
    }

    public boolean isArrayClass() {
        return this.getClassName().startsWith("[");
    }
}
