package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedConstantModule;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class ModuleHashEntry extends ClassFileComponent {
    public final byte[] hash;
    public ResolvedConstantModule module;
    public boolean valid;

    public ModuleHashEntry(ClassFileComponent classFileComponent,
            ClassFileInputStream classFileInputStream) throws ClassFileFormatException, IOException {
        super(classFileComponent);
        int value = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
        if (constantPoolEntry == null) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in attribute : " + value + " : File is probably corrupt (T)"
            );
        }

        if (!(constantPoolEntry instanceof ResolvedConstantModule)) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName()
                            + " : Invalid attribute : "
                            + value
                            + " : '"
                            + constantPoolEntry.getClass().getName()
                            + "' : File is probably corrupt (U)"
            );
        }

        this.module = (ResolvedConstantModule) constantPoolEntry;
        int count = classFileInputStream.readUnsignedShort();
        this.hash = new byte[count];

        for (int i = 0; i < count; i++) {
            this.hash[i] = (byte) classFileInputStream.readUnsignedByte();
        }

        this.valid = true;
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        this.module.registerUsage(usedConstantsCollector, this, this.getParent());
    }

    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.module);
        DataOutputStream dataOutputStream1;
        byte[] bd;
        if (constantPoolEntry != null) {
            dataOutputStream.writeShort(constantPoolEntry.getIndex());
            dataOutputStream1 = dataOutputStream;
            bd = this.hash;
        } else {
            dataOutputStream.writeShort(this.module.getIndex());
            dataOutputStream1 = dataOutputStream;
            bd = this.hash;
        }

        dataOutputStream1.writeShort(bd.length);
        int index = 0;
        int index2 = 0;

        for (byte[] hash = this.hash; index2 < hash.length; hash = this.hash) {
            dataOutputStream.writeByte(this.hash[index]);
            index2 = ++index;
        }
    }

    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.module.getIndex());
        dataOutputStream.writeShort(this.hash.length);
        int index = 0;
        int index2 = 0;

        for (byte[] hash = this.hash; index2 < hash.length; hash = this.hash) {
            dataOutputStream.writeByte(this.hash[index]);
            index2 = ++index;
        }
    }
}
