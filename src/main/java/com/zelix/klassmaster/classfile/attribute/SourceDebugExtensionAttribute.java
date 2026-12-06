package com.zelix.klassmaster.classfile.attribute;

import com.zelix.klassmaster.classfile.ClassFileComponent;
import com.zelix.klassmaster.classfile.ClassFileInputStream;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.constpool.UsedConstantsCollector;
import com.zelix.klassmaster.classfile.constpool.Utf8ConstantReplaceable;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.BooleanFlag;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;

public class SourceDebugExtensionAttribute extends Attribute implements Utf8ConstantReplaceable {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public byte[] debugExtension = new byte[this.length];

    public SourceDebugExtensionAttribute(ClassFileComponent classFileComponent, int value, String text,
            ClassFileInputStream classFileInputStream, ListMultimap listMultimap) throws IOException {
        super(classFileComponent, value, text, classFileInputStream, listMultimap);
        classFileInputStream.read(this.debugExtension);
    }

    private static void staticInit() {}

    @Override
    public void collectUsedConstants(char character, int value, UsedConstantsCollector usedConstantsCollector, char bc) {
        usedConstantsCollector.markUsed(this.nameConstant, this, this.getParent());
    }

    @Override
    public int getLength() {
        return this.debugExtension.length;
    }

    @Override
    public void remapClassNames(Object context, Object context2, Object context3,
            Object hashMap2) throws ZKMProcessingException {
        HashMap hashMap = (HashMap) hashMap2;
        String text = new String(this.debugExtension);
        if ((HiddenOptionFlags.TRANSLATE_KOTLIN || HiddenOptionFlags.TRANSLATE_KOTLIN_METADATA) && text.startsWith("SMAP") && text.indexOf("Kotlin") > -1) {
            boolean flag = false;
            StringBuilder stringBuilder = new StringBuilder();
            StringTokenizer stringTokenizer = new StringTokenizer(text, "\n");
            BooleanFlag booleanFlag = new BooleanFlag();

            while (stringTokenizer.hasMoreTokens()) {
                String text2 = stringTokenizer.nextToken();
                String text3 = null;
                booleanFlag.setValue(false);
                if (ZKMStringUtils.countChar(text2, '/') >= 1 || this.getClassName().equals(text2)) {
                    text3 = ConstantPoolEntry.remapClassNameString(text2, hashMap, booleanFlag);
                }

                if (stringBuilder.length() > 0) {
                    stringBuilder.append("\n");
                }

                if (booleanFlag.getValue() && text3 != null && !text3.equals(text2)) {
                    flag = true;
                    stringBuilder.append(text3);
                } else {
                    stringBuilder.append(text2);
                }
            }

            if (flag) {
                this.debugExtension = stringBuilder.toString().getBytes();
            }
        }
    }

    @Override
    public void write(DataOutputStream dataOutputStream) throws IOException {
        super.write(dataOutputStream);
        dataOutputStream.write(this.debugExtension);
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
        dataOutputStream.write(this.debugExtension);
    }
}
