package com.zelix.klassmaster.classfile;

import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;

import java.util.List;
import java.util.Map;

public abstract class MemberSignatureBase {
    public final String name;
    public final String parameterDescriptor;

    public MemberSignatureBase(String text, String text2) {
        this.name = text.intern();
        this.parameterDescriptor = MethodSignature.getParameterPart(text2).intern();
    }

    public MemberSignatureBase(MemberSignatureBase memberSignatureBase1) {
        this.name = memberSignatureBase1.getName();
        this.parameterDescriptor = memberSignatureBase1.getParameterDescriptor();
    }

    public final String getNameWithParameters(Map map1) {
        return this.name + this.formatParameters(map1);
    }

    public boolean isConstructor() {
        return this.name.equals("<init>");
    }

    public boolean isStaticInitializer() {
        return this.name.equals("<clinit>");
    }

    public final String getName() {
        return this.name;
    }

    public final String formatParameters(Map map1) {
        return MethodSignature.formatParameterTypes(this.parameterDescriptor, map1);
    }

    public final String formatSignature() {
        List list1 = ConstantPoolEntry.getParameterJavaTypes(this.parameterDescriptor);
        StringBuilder stringBuilder = new StringBuilder();
        int count = list1.size();

        for (int i = 0; i < count; i++) {
            stringBuilder.append((String) list1.get(i));
            if (i < count - 1) {
                stringBuilder.append(", ");
            }
        }

        return this.name + "(" + stringBuilder.toString() + ")";
    }

    public abstract String getReturnDescriptor();

    public final String getParameterDescriptor() {
        return this.parameterDescriptor;
    }
}
