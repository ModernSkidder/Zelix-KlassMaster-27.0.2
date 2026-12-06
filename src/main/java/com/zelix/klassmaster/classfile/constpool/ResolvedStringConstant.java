package com.zelix.klassmaster.classfile.constpool;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class ResolvedStringConstant extends NumericConstantEntry implements Utf8ConstantReplaceable, ConstantKeyProvider {
    public static final ConstantPoolTag TAG = ConstantPoolTag.STRING;
    public ConstantUtf8 valueUtf8;
    public ResolvedStringConstant sourceConstant;
    public boolean fromClassFile;

    public ResolvedStringConstant(int value, AbstractConstantPool abstractConstantPool, ConstantUtf8 constantUtf8,
            ResolvedStringConstant resolvedStringConstant1, ListMultimap listMultimap, boolean fromClassFile) {
        super(value, abstractConstantPool);
        this.valueUtf8 = constantUtf8;
        if (listMultimap != null) {
            listMultimap.addValue(constantUtf8, this);
            this.sourceConstant = resolvedStringConstant1;
        } else {
            this.sourceConstant = resolvedStringConstant1;
        }

        this.fromClassFile = fromClassFile;
    }

    public ResolvedStringConstant(AbstractConstantPool abstractConstantPool, ConstantUtf8 constantUtf8, boolean flag) {
        this(0, abstractConstantPool, constantUtf8, null, null, flag);
    }

    public ResolvedStringConstant(ConstantString constantString, ConstantUtf8 constantUtf8, ListMultimap listMultimap) {
        super(constantString.index, constantString.constantPool);
        this.valueUtf8 = constantUtf8;
        listMultimap.addValue(constantUtf8, this);
        this.fromClassFile = true;
    }

    @Override
    public void replaceUtf8Constant(ConstantUtf8 constantUtf8, ConstantUtf8 constantUtf81) {
        if (this.valueUtf8 == constantUtf8) {
            this.valueUtf8 = constantUtf81;
        }
    }

    @Override
    public final String getEditableValue() {
        return this.getValueString();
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
    public String getConstantKey() {
        return this.valueUtf8.getValue();
    }

    @Override
    public ConstantPoolTag getTag() {
        return TAG;
    }

    public ResolvedStringConstant getSourceConstant() {
        return this.sourceConstant;
    }

    @Override
    public String getDisplayString() {
        return "\"" + this.getValueString() + "\"";
    }

    @Override
    public String getTypeName() {
        return "string";
    }

    @Override
    public boolean registerUsage(UsedConstantsCollector usedConstantsCollector, Object context, Object context2) {
        return usedConstantsCollector.markUsed(this, context, context2);
    }

    public boolean isFromClassFile() {
        return this.fromClassFile;
    }

    @Override
    public void writeTo(DataOutputStream dataOutputStream) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        dataOutputStream.writeShort(this.valueUtf8.getIndex());
    }

    public ConstantUtf8 getValueUtf8() {
        return this.valueUtf8;
    }

    @Override
    public void writeRemappedTo(DataOutputStream dataOutputStream, Map map1) throws IOException {
        dataOutputStream.writeByte(TAG.getTagValue());
        ConstantUtf8 constantUtf8 = (ConstantUtf8) map1.get(this.valueUtf8);
        if (constantUtf8 != null) {
            dataOutputStream.writeShort(constantUtf8.getIndex());
        } else {
            dataOutputStream.writeShort(this.valueUtf8.getIndex());
        }
    }

    @Override
    public void setValueFromString(String value) throws ZKMException, IOException {
        this.valueUtf8.setValue(value);
        this.notifyObservers();
    }

    @Override
    public String getValueString() {
        return this.valueUtf8.getValue();
    }

    public void setFromClassFile() {
        this.fromClassFile = false;
    }
}
