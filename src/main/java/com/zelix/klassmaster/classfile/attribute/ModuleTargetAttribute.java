package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class ModuleTargetAttribute extends ParsedAttributeBase implements Utf8ConstantReplaceable {
    public ConstantUtf8 targetPlatform;

    public ModuleTargetAttribute(ClassFileComponent classFileComponent, int n, String text,
            ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws ClassFileFormatException, IOException {
        super(classFileComponent, n, text, classFileInputStream, listMultimap);
        this.rawBytes = new byte[this.length];
        classFileInputStream.read(this.rawBytes);
        ClassFileInputStream classFileInputStream2 = ClassFileInputStream.fromBytes(this.rawBytes, false);
        Throwable throwable = null;
        try {
            int value = classFileInputStream2.readUnsignedShort();
            if (value != 0) {
                ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
                if (constantPoolEntry == null) {
                    this.valid = false;
                    throw new ClassFileFormatException(classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in attribute : " + value + " : File is probably corrupt (AP)");
                }
                if (!(constantPoolEntry instanceof ConstantUtf8)) {
                    this.valid = false;
                    throw new ClassFileFormatException(classFileComponent.getOwningClass().getLocationName() + " : Invalid attribute : " + value + " : '" + constantPoolEntry.getClass().getName() + "' : File is probably corrupt (AQ)");
                }
                this.targetPlatform = (ConstantUtf8) constantPoolEntry;
                listMultimap.addValue(this.targetPlatform, this);
            }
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
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf82) {
        if (this.valid) {
            if (this.targetPlatform == constantUtf8) {
                this.targetPlatform = constantUtf82;
            } else {
                super.replaceUtf8Constant(constantUtf8, constantUtf82);
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map, Object context) throws IOException {
        super.write(dataOutputStream);
        if (this.valid) {
            if (this.targetPlatform != null) {
                ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) ((Map) map).get(this.targetPlatform);
                if (constantPoolEntry != null) {
                    dataOutputStream.writeShort(constantPoolEntry.getIndex());
                } else {
                    dataOutputStream.writeShort(this.targetPlatform.getIndex());
                }
            } else {
                dataOutputStream.writeShort(0);
            }
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (this.valid) {
            if (this.targetPlatform != null) {
                dataOutputStream.writeShort(this.targetPlatform.getIndex());
            } else {
                dataOutputStream.writeShort(0);
            }
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    @Override
    public void remapClassNames(Object context, Object context2, Object context3,
            Object context4) throws ZKMProcessingException {}

    @Override
    public void collectUsedConstants(char c, int n, UsedConstantsCollector usedConstantsCollector, char character) {
        this.nameConstant.registerUsage(usedConstantsCollector, this, this.getParent());
        if (this.valid && this.targetPlatform != null) {
            this.targetPlatform.registerUsage(usedConstantsCollector, this, this.getParent());
        }
    }
}
