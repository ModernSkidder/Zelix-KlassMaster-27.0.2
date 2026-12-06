package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class ModuleHashesAttribute extends ParsedAttributeBase implements Utf8ConstantReplaceable {
    public ConstantUtf8 algorithm;
    public ModuleHashEntry[] hashEntries;

    public ModuleHashesAttribute(ClassFileComponent classFileComponent, int n, String text,
            ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap) throws ClassFileFormatException, IOException {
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
                throw new ClassFileFormatException(classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in attribute : " + value + " : File is probably corrupt (V)");
            }
            if (!(constantPoolEntry instanceof ConstantUtf8)) {
                this.valid = false;
                throw new ClassFileFormatException(classFileComponent.getOwningClass().getLocationName() + " : Invalid attribute : " + value + " : '" + constantPoolEntry.getClass().getName() + "' : File is probably corrupt (W)");
            }
            this.algorithm = (ConstantUtf8) constantPoolEntry;
            listMultimap.addValue(this.algorithm, this);
            int count = classFileInputStream2.readUnsignedShort();
            this.hashEntries = new ModuleHashEntry[count];
            for (int i = 0; i < count; ++i) {
                try {
                    this.hashEntries[i] = new ModuleHashEntry(this, classFileInputStream2);
                    continue;
                } catch (ZKMRuntimeException zkmRuntimeException) {
                    throw zkmRuntimeException;
                } catch (ClassFileFormatException classFileFormatException) {
                    this.valid = false;
                    throw classFileFormatException;
                }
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
    public void collectUsedConstants(char c, int n, UsedConstantsCollector usedConstantsCollector, char character) {
        this.nameConstant.registerUsage(usedConstantsCollector, this, this.getParent());
        if (this.valid) {
            this.algorithm.registerUsage(usedConstantsCollector, this, this.getParent());
            int index = 0;
            int index2 = 0;
            ModuleHashEntry[] moduleHashEntryArray = this.hashEntries;
            while (index2 < moduleHashEntryArray.length) {
                this.hashEntries[index].collectUsedConstants('\u0000', 1103830477, usedConstantsCollector, '\u978d');
                index2 = ++index;
                moduleHashEntryArray = this.hashEntries;
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map2, Object context) throws IOException {
        Map map = (Map) map2;
        super.write(dataOutputStream);
        if (this.valid) {
            ModuleHashEntry[] moduleHashEntryArray;
            DataOutputStream dataOutputStream2;
            ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map.get(this.algorithm);
            if (constantPoolEntry != null) {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
                dataOutputStream2 = dataOutputStream;
                moduleHashEntryArray = this.hashEntries;
            } else {
                dataOutputStream.writeShort(this.algorithm.getIndex());
                dataOutputStream2 = dataOutputStream;
                moduleHashEntryArray = this.hashEntries;
            }
            dataOutputStream2.writeShort(moduleHashEntryArray.length);
            int n = 0;
            int index = 0;
            ModuleHashEntry[] moduleHashEntryArray2 = this.hashEntries;
            while (index < moduleHashEntryArray2.length) {
                this.hashEntries[n].writeRemapped(dataOutputStream, map);
                index = ++n;
                moduleHashEntryArray2 = this.hashEntries;
            }
            return;
        }
        dataOutputStream.write(this.rawBytes);
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (this.valid) {
            dataOutputStream.writeShort(this.algorithm.getIndex());
            dataOutputStream.writeShort(this.hashEntries.length);
            int n = 0;
            int index = 0;
            ModuleHashEntry[] moduleHashEntryArray = this.hashEntries;
            while (index < moduleHashEntryArray.length) {
                this.hashEntries[n].writeTo(dataOutputStream);
                index = ++n;
                moduleHashEntryArray = this.hashEntries;
            }
            return;
        }
        dataOutputStream.write(this.rawBytes);
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf82) {
        if (this.valid) {
            if (this.algorithm == constantUtf8) {
                this.algorithm = constantUtf82;
            } else {
                super.replaceUtf8Constant(constantUtf8, constantUtf82);
            }
        }
    }

    @Override
    public void remapClassNames(Object context, Object context2, Object context3,
            Object context4) throws ZKMProcessingException {}
}
