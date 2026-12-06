package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class ResolvedPackageConstant extends ConstantPoolEntry
        implements Utf8ConstantReplaceable, ConstantReferenceVisitable {
    public static final ConstantPoolTag TAG = ConstantPoolTag.PACKAGE;
    public ConstantUtf8 nameUtf8;

    public ResolvedPackageConstant(ConstantPackage constantPackage, ConstantUtf8 constantUtf8,
            ListMultimap listMultimap) {
        super(constantPackage.index, constantPackage.constantPool);
        this.nameUtf8 = constantUtf8;
        listMultimap.addValue(constantUtf8, this);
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

    @Override
    public String getValueString() {
        return this.nameUtf8.getValue();
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    @Override
    public String getDisplayString() {
        return "\"" + this.getValueString() + "\"";
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    public ConstantUtf8 getNameUtf8() {
        return this.nameUtf8;
    }

    public void remapName(Map map1) {
        String value = this.nameUtf8.getValue();
        String value2 = (String) ZKMUtils.mapOrSelf(value, map1);
        if (!value.equals(value2)) {
            this.nameUtf8.setValue(value2);
        }
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.nameUtf8 == constantUtf8) {
            this.nameUtf8 = constantUtf81;
        }
    }

    @Override
    public String getAbbreviatedValue() {
        String text = ZKMUtils.escapeJavaString(this.getValueString());
        if (text.length() > 200) {
            text = text.substring(0, 50) + "...<" + (text.length() - 100) + " CHARS>..." + text.substring(text.length() - 50);
        }

        return text;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeShort(this.nameUtf8.getIndex());
    }
}
