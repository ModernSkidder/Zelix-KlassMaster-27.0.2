package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.ConstantUtf8;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ByteConversionUtils;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ThreeKeyMultiMap;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

public class UnknownAttribute extends Attribute implements Utf8ConstantReplaceable {
    public static final Object NON_UTF8_MARKER = new Object();
    public byte[] rawBytes = new byte[this.length];
    public boolean parsedAsIndices;
    public boolean commonAcrossClasses;
    public int[] rawIndices;
    public ArrayList referencedConstants;

    public UnknownAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap,
            ThreeKeyMultiMap threeKeyMultiMap) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        classFileInputStream.read(this.rawBytes);
        if (this.rawBytes.length % 2 == 0) {
            String name = classFileComponent.getClass().getName();
            this.parsedAsIndices = true;
            this.commonAcrossClasses = true;
            int count = this.rawBytes.length / 2;
            this.rawIndices = new int[count];
            this.referencedConstants = new ArrayList(count);
            int bc = 0;

            for (int i = 0; i < count; i++) {
                int be = ByteConversionUtils.bytesToUnsignedShort(this.rawBytes[bc++], this.rawBytes[bc++]);
                this.rawIndices[i] = be;
                ConstantPoolEntry constantPoolEntry = classFileComponent.getConstantPoolEntry(be);
                ArrayList arrayList;
                if (constantPoolEntry != null) {
                    if (constantPoolEntry instanceof ConstantUtf8) {
                        this.referencedConstants.add(constantPoolEntry);
                        threeKeyMultiMap.addValue(name, this.getAttributeName(), this, constantPoolEntry);
                        listMultimap.addValue((ConstantUtf8) constantPoolEntry, this);
                        continue;
                    }

                    arrayList = this.referencedConstants;
                } else {
                    arrayList = this.referencedConstants;
                }

                arrayList.add(null);
                threeKeyMultiMap.addValue(name, this.getAttributeName(), this, NON_UTF8_MARKER);
            }
        }
    }

    @Override
    public void writeRemapped(DataOutputStream dataOutputStream, Object map,
            Object scriptEnvironment) throws IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        Map map1 = (Map) map;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        Map map2 = map1;
        ScriptEnvironment scriptEnvironment3 = scriptEnvironment2;
        Map map3 = map2;
        DataOutputStream dataOutputStream1 = dataOutputStream;
        super.writeRemapped(dataOutputStream1, map3, scriptEnvironment3);
        if (this.parsedAsIndices) {
            int index = 0;
            int index2 = index;

            for (ArrayList arrayList = this.referencedConstants; index2 < arrayList.size(); arrayList = this.referencedConstants) {
                Object constantPoolEntry2 = this.referencedConstants.get(index);
                if (constantPoolEntry2 == null) {
                    dataOutputStream.writeShort(this.rawIndices[index]);
                } else {
                    ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) constantPoolEntry2;
                    ConstantPoolEntry constantPoolEntry1 = (ConstantPoolEntry) map1.get(constantPoolEntry);
                    if (constantPoolEntry1 != null) {
                        dataOutputStream.writeShort(constantPoolEntry1.getIndex());
                    } else {
                        dataOutputStream.writeShort(constantPoolEntry.getIndex());
                    }
                }

                index2 = ++index;
            }
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    public void setParsedAsIndices() {
        this.parsedAsIndices = false;
        if (!this.parsedAsIndices) {
            this.rawIndices = null;
            this.referencedConstants = null;
            this.commonAcrossClasses = false;
        }
    }

    public boolean isCommonAcrossClasses() {
        return this.commonAcrossClasses;
    }

    public void setCommonAcrossClasses(boolean commonAcrossClasses) {
        this.commonAcrossClasses = commonAcrossClasses;
    }

    public void clearReferenceAt(int value) {
        this.referencedConstants.set(value, null);
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        if (this.parsedAsIndices) {
            int index = 0;
            int index2 = index;

            for (ArrayList arrayList = this.referencedConstants; index2 < arrayList.size(); arrayList = this.referencedConstants) {
                Object constantPoolEntry2 = this.referencedConstants.get(index);
                if (constantPoolEntry2 == null) {
                    dataOutputStream.writeShort(this.rawIndices[index]);
                } else {
                    ConstantPoolEntry constantPoolEntry = (ConstantPoolEntry) constantPoolEntry2;
                    dataOutputStream.writeShort(constantPoolEntry.getIndex());
                }

                index2 = ++index;
            }
        } else {
            dataOutputStream.write(this.rawBytes);
        }
    }

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.nameConstant == constantUtf8) {
            this.nameConstant = constantUtf81;
        } else {
            if (this.parsedAsIndices) {
                int index = 0;
                int index2 = index;

                for (ArrayList arrayList = this.referencedConstants; index2 < arrayList.size(); arrayList = this.referencedConstants) {
                    if (this.referencedConstants.get(index) == constantUtf8) {
                        this.referencedConstants.set(index, constantUtf81);
                        break;
                    }

                    index2 = ++index;
                }
            }
        }
    }
}
