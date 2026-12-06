package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.constpool.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.obfuscator.trim.TrimProcessor;
import com.zelix.klassmaster.util.ByteConversionUtils;
import com.zelix.klassmaster.util.ListMultimap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;

public class InnerClassEntry extends ClassFileComponent implements Utf8ConstantReplaceable, ClassConstantReplaceable {
    public boolean valid = true;
    public int accessFlags;
    public ResolvedClassConstant innerClass;
    public ResolvedClassConstant outerClass;
    public ConstantUtf8 innerName;
    public byte[] rawBytes;

    public InnerClassEntry(ClassFileComponent classFileComponent, ClassFileInputStream classFileInputStream,
            ListMultimap listMultimap, ListMultimap listMultimap1) throws IOException {
        super(classFileComponent);
        int value = classFileInputStream.readUnsignedShort();
        int value2 = classFileInputStream.readUnsignedShort();
        int bc = classFileInputStream.readUnsignedShort();
        this.accessFlags = classFileInputStream.readUnsignedShort();
        ConstantPoolEntry constantPoolEntry = this.getConstantPoolEntry(value);
        ConstantPoolEntry constantPoolEntry1 = this.getConstantPoolEntry(value2);
        ConstantPoolEntry constantPoolEntry2 = this.getConstantPoolEntry(bc);
        if (constantPoolEntry instanceof ResolvedClassConstant) {
            if (value2 != 0 && !(constantPoolEntry1 instanceof ResolvedClassConstant)) {
                this.valid = false;
            } else {
                this.innerClass = (ResolvedClassConstant) constantPoolEntry;
                listMultimap1.addValue(this.innerClass, this);
                if (value2 != 0) {
                    this.outerClass = (ResolvedClassConstant) constantPoolEntry1;
                    listMultimap1.addValue(this.outerClass, this);
                }

                if (bc != 0) {
                    if (constantPoolEntry2 instanceof ConstantUtf8) {
                        this.innerName = (ConstantUtf8) constantPoolEntry2;
                        listMultimap.addValue(this.innerName, this);
                    } else {
                        this.valid = false;
                    }
                }
            }
        } else {
            this.valid = false;
        }

        if (!this.valid) {
            this.rawBytes = new byte[8];
            this.rawBytes[0] = (byte) ByteConversionUtils.highByte(value);
            this.rawBytes[1] = (byte) ByteConversionUtils.lowByte(value);
            this.rawBytes[2] = (byte) ByteConversionUtils.highByte(value2);
            this.rawBytes[3] = (byte) ByteConversionUtils.lowByte(value2);
            this.rawBytes[4] = (byte) ByteConversionUtils.highByte(bc);
            this.rawBytes[5] = (byte) ByteConversionUtils.lowByte(bc);
            this.rawBytes[6] = (byte) ByteConversionUtils.highByte(this.accessFlags);
            this.rawBytes[7] = (byte) ByteConversionUtils.lowByte(this.accessFlags);
        }
    }

    public boolean isStatic() {
        return (this.accessFlags & 8) != 0;
    }

    public void syncInnerNameWithClass() {
        if (this.innerName != null && this.innerName.getValue().length() > 0) {
            String className = this.innerClass.getClassName();
            int value = className.lastIndexOf(36);
            String value2;
            ConstantUtf8 constantUtf8;
            if (value != -1) {
                value2 = className.substring(value + 1);
                constantUtf8 = this.innerName;
            } else {
                value2 = "";
                constantUtf8 = this.innerName;
            }

            constantUtf8.setValue(value2);
        }
    }

    public String getCommonOuterPrefix() {
        if (this.outerClass == null) {
            return null;
        }

        String className = this.outerClass.getClassName();
        String className2 = this.innerClass.getClassName();

        while (className2 != null && !className.startsWith(className2)) {
            int index = className2.lastIndexOf("$");
            if (index > 0) {
                className2 = className2.substring(0, index);
            } else {
                className2 = null;
            }
        }

        return className2;
    }

    public boolean isInnerClassInSet(HashSet hashSet) {
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(this.innerClass.getClassName());
        return programClass1 != null ? hashSet.contains(programClass1) : false;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.innerName == constantUtf8) {
            this.innerName = constantUtf81;
        }
    }

    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        if (this.valid) {
            dataOutputStream.writeShort(this.innerClass.getIndex());
            dataOutputStream.writeShort(this.outerClass == null ? 0 : this.outerClass.getIndex());
            dataOutputStream.writeShort(this.innerName == null ? 0 : this.innerName.getIndex());
            dataOutputStream.writeShort(this.accessFlags);
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public int getAccessFlags() {
        return this.accessFlags;
    }

    @Override
    public void collectUsedConstants(char character, int index, UsedConstantsCollector usedConstantsCollector, char bc) {
        if (this.innerClass != null) {
            this.innerClass.registerUsage(usedConstantsCollector, this, this);
        }

        InnerClassEntry innerClassEntry2 = this;
        if (index > 0) {
            if (this.outerClass != null) {
                this.outerClass.registerUsage(usedConstantsCollector, this, this);
            }

            innerClassEntry2 = this;
        }

        if (innerClassEntry2.innerName != null) {
            this.innerName.registerUsage(usedConstantsCollector, this, this);
        }
    }

    public String getInnerSimpleName() {
        if (this.innerName != null) {
            String value = this.innerName.getValue();
            if (!value.equals("")) {
                return value;
            }
        }

        return null;
    }

    @Override
    public void replaceClassConstant(ResolvedClassConstant resolvedClassConstant,
            ResolvedClassConstant resolvedClassConstant1) {
        if (resolvedClassConstant == this.innerClass) {
            this.innerClass = resolvedClassConstant1;
        }

        if (resolvedClassConstant == this.outerClass) {
            this.outerClass = resolvedClassConstant1;
        }
    }

    public void writeRemapped(DataOutputStream dataOutputStream, Map map1) throws IOException {
        if (this.valid) {
            ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) map1.get(this.innerClass);
            if (constantPoolEntry != null) {
                dataOutputStream.writeShort(constantPoolEntry.getIndex());
            } else {
                dataOutputStream.writeShort(this.innerClass.getIndex());
            }

            if (this.outerClass != null) {
                ConstantPoolEntry constantPoolEntry1 = (ConstantPoolEntry) map1.get(this.outerClass);
                if (constantPoolEntry1 != null) {
                    dataOutputStream.writeShort(constantPoolEntry1.getIndex());
                } else {
                    dataOutputStream.writeShort(this.outerClass.getIndex());
                }
            } else {
                dataOutputStream.writeShort(0);
            }

            if (this.innerName == null) {
                dataOutputStream.writeShort(0);
            } else {
                ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(this.innerName);
                if (constantUtf8 != null) {
                    dataOutputStream.writeShort(constantUtf8.getIndex());
                } else {
                    dataOutputStream.writeShort(this.innerName.getIndex());
                }
            }

            dataOutputStream.writeShort(this.accessFlags);
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public String getOuterClassName() {
        if (this.outerClass != null) {
            String className = this.outerClass.getClassName();
            if (!className.equals("")) {
                return className;
            }
        }

        return null;
    }

    public String getInnerClassName() {
        if (this.innerClass != null) {
            String className = this.innerClass.getClassName();
            if (!className.equals("")) {
                return className;
            }
        }

        return null;
    }

    public boolean isInnerClassTrimmed(TrimProcessor trimProcessor1) {
        ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(this.innerClass.getClassName());
        return programClass1 != null ? !trimProcessor1.isClassOrOuterExcluded(programClass1) : false;
    }

    public void collectReferencedClasses(HashSet hashSet) {
        if (this.outerClass != null) {
            ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(this.outerClass.getClassName());
            if (programClass1 != null) {
                hashSet.add(programClass1);
            }
        }

        if (this.innerClass != null) {
            ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(this.innerClass.getClassName());
            if (programClass2 != null) {
                hashSet.add(programClass2);
            }
        }
    }
}
