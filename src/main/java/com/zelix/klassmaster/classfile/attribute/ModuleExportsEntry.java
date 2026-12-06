package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.AccessFlags;
import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ResolvedConstantModule;
import com.zelix.klassmaster.classfile.constpool.ResolvedPackageConstant;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.exceptions.ClassFileFormatException;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;

public class ModuleExportsEntry extends ClassFileComponent {
    public final AccessFlags exportsFlags;
    public final ResolvedConstantModule[] exportsTo;
    public ResolvedPackageConstant exportedPackage;

    public ModuleExportsEntry(ClassFileComponent classFileComponent,
            ClassFileInputStream classFileInputStream) throws ClassFileFormatException, IOException {
        super(classFileComponent);
        int value = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(value);
        if (constantPoolEntry == null) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName() + " : Illegal constant pool index in attribute : " + value + " : File is probably corrupt (P)"
            );
        }

        if (!(constantPoolEntry instanceof ResolvedPackageConstant)) {
            throw new ClassFileFormatException(
                    classFileComponent.getOwningClass().getLocationName()
                            + " : Invalid attribute : "
                            + value
                            + " : '"
                            + constantPoolEntry.getClass().getName()
                            + "' : File is probably corrupt (Q)"
            );
        }

        this.exportedPackage = (ResolvedPackageConstant) constantPoolEntry;
        this.exportsFlags = new AccessFlags(this, classFileInputStream);
        int count = classFileInputStream.readUnsignedShort();
        this.exportsTo = new ResolvedConstantModule[count];

        for (int i = 0; i < count; i++) {
            int bd = classFileInputStream.readUnsignedShort();
            constantPoolEntry = classFileComponent.getConstantPoolEntry(bd);
            if (constantPoolEntry == null) {
                throw new ClassFileFormatException(
                        classFileComponent.getOwningClass().getLocationName()
                                + " : Illegal constant pool index in attribute : "
                                + bd
                                + " : File is probably corrupt (R)"
                );
            }

            if (!(constantPoolEntry instanceof ResolvedConstantModule)) {
                throw new ClassFileFormatException(
                        classFileComponent.getOwningClass().getLocationName()
                                + " : Invalid attribute : "
                                + bd
                                + " : '"
                                + constantPoolEntry.getClass().getName()
                                + "' : File is probably corrupt (S)"
                );
            }

            this.exportsTo[i] = (ResolvedConstantModule) constantPoolEntry;
        }

        if (!ZKMUtils.allUnique(this.exportsTo)) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("Invalid 'Module' attribute in class '");
            stringBuilder.append(this.getLocationName());
            stringBuilder.append("' : Duplicate 'export to' module names : ");
            int be = 0;
            int bf = 0;

            for (ResolvedConstantModule[] resolvedConstantModules = this.exportsTo; bf < resolvedConstantModules.length; resolvedConstantModules = this.exportsTo) {
                stringBuilder.append(this.exportsTo[be].getValueString());
                if (be < this.exportsTo.length - 1) {
                    stringBuilder.append(", ");
                }

                bf = ++be;
            }

            ZKMAssert.assertTrue(false, new String[]{stringBuilder.toString()});
        }
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        usedConstantsCollector.markUsed(this.exportedPackage, this, this.getParent());

        for (ResolvedConstantModule resolvedConstantModule : this.exportsTo) {
            usedConstantsCollector.markUsed(resolvedConstantModule, this, this.getParent());
        }
    }

    public void writeRemapped(DataOutputStream dataOutputStream) throws IOException {
        this.writeTo(dataOutputStream);
    }

    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeShort(this.exportedPackage.getIndex());
        dataOutputStream.writeShort(this.exportsFlags.getFlags());
        dataOutputStream.writeShort(this.exportsTo.length);

        for (ResolvedConstantModule resolvedConstantModule : this.exportsTo) {
            dataOutputStream.writeShort(resolvedConstantModule.getIndex());
        }
    }
}
