package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class NestHostAttribute extends ParsedAttributeBase implements Utf8ConstantReplaceable, ClassConstantReplaceable {
    public ResolvedClassConstant hostClass;

    public NestHostAttribute(ClassFileComponent classFileComponent, int n, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap,
            ListMultimap listMultimap2) throws ClassFileFormatException, IOException {
        super(classFileComponent, n, text, classFileInputStream, listMultimap);
        this.rawBytes = new byte[this.length];
        classFileInputStream.read(this.rawBytes);
        ClassFileInputStream classFileInputStream2 = ClassFileInputStream.fromBytes(this.rawBytes, false);
        Throwable throwable = null;
        try {
            int value = classFileInputStream2.readUnsignedShort();
            ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
            if (constantPoolEntry == null) {
                this.valid = false;
                throw new ClassFileFormatException(classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in '" + "NestHost" + "' attribute : " + value + " : '" + this.getLocationName() + "' : File is probably corrupt (AV)");
            }
            if (!(constantPoolEntry instanceof ResolvedClassConstant)) {
                this.valid = false;
                throw new ClassFileFormatException(classFileComponent.getOwningClass().getLocationName() + " : Invalid attribute : '" + "NestHost" + "' : " + value + " : '" + this.getLocationName() + "' : File is probably corrupt (AW)");
            }
            this.hostClass = (ResolvedClassConstant) constantPoolEntry;
            listMultimap2.addValue(this.hostClass, this);
            if (classFileInputStream2 == null) return;
        } catch (Throwable throwable2) {
            try {
                throwable = throwable2;
                throw throwable2;
            } catch (Throwable throwable3) {
                if (classFileInputStream2 == null) throw throwable3;
                if (throwable != null) {
                    try {
                        classFileInputStream2.close();
                        throw throwable3;
                    } catch (Throwable throwable4) {
                        throwable.addSuppressed(throwable4);
                    }
                    throw throwable3;
                }
                classFileInputStream2.close();
                throw throwable3;
            }
        }
        classFileInputStream2.close();
        return;
    }

    @Override
    public void remapClassNames(Object context, Object context2, Object context3,
            Object context4) throws ZKMProcessingException {}

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant2) {
        if (this.hostClass == resolvedClassConstant) {
            this.hostClass = resolvedClassConstant2;
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map, Object context) throws IOException {
        super.write(dataOutputStream);
        if (this.valid) {
            ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) ((Map) map).get(this.hostClass);
            if (constantPoolEntry != null) {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
            } else {
                dataOutputStream.writeShort(this.hostClass.getIndex());
            }
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public String getHostClassName() {
        return this.hostClass.getClassName();
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (this.valid) {
            dataOutputStream.writeShort(this.hostClass.getIndex());
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    @Override
    public void collectUsedConstants(char c, int n, UsedConstantsCollector usedConstantsCollector, char character) {
        this.nameConstant.registerUsage(usedConstantsCollector, this, this.getParent());
        if (this.valid) {
            this.hostClass.registerUsage(usedConstantsCollector, this, this.getParent());
        }
    }
}
