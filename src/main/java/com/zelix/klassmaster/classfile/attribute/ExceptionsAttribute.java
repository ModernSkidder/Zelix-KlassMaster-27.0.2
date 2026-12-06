package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ArrayEnumeration;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Map;

public class ExceptionsAttribute extends Attribute implements ClassConstantReplaceable {
    public int exceptionCount;
    public ResolvedClassConstant[] exceptionClasses;

    public ExceptionsAttribute(ConstantUtf8 constantUtf8, ResolvedClassConstant[] resolvedClassConstants) {
        super(null, constantUtf8, resolvedClassConstants.length * 2 + 2);
        this.exceptionCount = resolvedClassConstants.length;
        this.exceptionClasses = resolvedClassConstants;
    }

    public ExceptionsAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap,
            ListMultimap listMultimap1) throws ClassFileFormatException, IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        this.exceptionCount = classFileInputStream.readUnsignedShort();
        this.exceptionClasses = new ResolvedClassConstant[this.exceptionCount];
        int index2 = 0;
        int bd = 0;

        for (int i = this.exceptionCount; bd < i; i = this.exceptionCount) {
            int bc = classFileInputStream.readUnsignedShort();
            ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(bc);
            if (!(constantPoolEntry instanceof ResolvedClassConstant)) {
                throw new ClassFileFormatException(this.getClassName() + " : " + "Invalid Class index in Exception Attribute");
            }

            this.exceptionClasses[index2] = (ResolvedClassConstant) constantPoolEntry;
            listMultimap1.addValue(this.exceptionClasses[index2], this);
            bd = ++index2;
        }
    }

    public Enumeration getExceptionClassNames() {
        String[] strings = new String[this.exceptionClasses.length];
        int index = 0;
        int index2 = 0;

        for (ResolvedClassConstant[] resolvedClassConstants = this.exceptionClasses;
             index2 < resolvedClassConstants.length;
             resolvedClassConstants = this.exceptionClasses
        ) {
            strings[index] = this.exceptionClasses[index].getClassName();
            index2 = ++index;
        }

        return new ArrayEnumeration(strings);
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        dataOutputStream.writeShort(this.exceptionCount);
        int index = 0;
        int index2 = 0;

        for (int i = this.exceptionCount; index2 < i; i = this.exceptionCount) {
            dataOutputStream.writeShort(this.exceptionClasses[index].getIndex());
            index2 = ++index;
        }
    }

    public ResolvedClassConstant getExceptionClass(int index) {
        return this.exceptionClasses[index];
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment3 = scriptEnvironment2;
        Map map3 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map3, scriptEnvironment3);
        dataOutputStream.writeShort(this.exceptionCount);
        int index = 0;
        int index2 = 0;

        for (int i = this.exceptionCount; index2 < i; i = this.exceptionCount) {
            ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.exceptionClasses[index]);
            if (constantPoolEntry != null) {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
            } else {
                dataOutputStream.writeShort(this.exceptionClasses[index].getIndex());
            }

            index2 = ++index;
        }
    }

    public Enumeration getExceptionClasses() {
        ResolvedClassConstant[] resolvedClassConstants = new ResolvedClassConstant[this.exceptionClasses.length];
        int index = 0;
        int index2 = 0;

        for (ResolvedClassConstant[] resolvedClassConstants1 = this.exceptionClasses;
             index2 < resolvedClassConstants1.length;
             resolvedClassConstants1 = this.exceptionClasses
        ) {
            resolvedClassConstants[index] = this.exceptionClasses[index];
            index2 = ++index;
        }

        return new ArrayEnumeration(resolvedClassConstants);
    }

    @Override
    public void collectUsedConstants(char index, int bd, UsedConstantsCollector usedConstantsCollector, char be) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this);
        int index2 = 0;
        int bc = 0;
        ResolvedClassConstant[] resolvedClassConstants = this.exceptionClasses;

        while (true) {
            if (bc < resolvedClassConstants.length) {
                this.exceptionClasses[index2].registerUsage(usedConstantsCollector, this, this);
            } else if (index >= 0) {
                return;
            }

            bc = ++index2;
            resolvedClassConstants = this.exceptionClasses;
        }
    }

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        int index = 0;
        int index2 = 0;

        for (ResolvedClassConstant[] resolvedClassConstants = this.exceptionClasses;
             index2 < resolvedClassConstants.length;
             resolvedClassConstants = this.exceptionClasses
        ) {
            if (this.exceptionClasses[index] == resolvedClassConstant) {
                this.exceptionClasses[index] = resolvedClassConstant1;
                break;
            }

            index2 = ++index;
        }
    }

    public int getExceptionCount() {
        return this.exceptionCount;
    }
}
