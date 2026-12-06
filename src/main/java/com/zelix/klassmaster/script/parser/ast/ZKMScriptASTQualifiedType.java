package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

public class ZKMScriptASTQualifiedType extends ZKMScriptSimpleNode {
    public static Map primitiveDescriptors;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public int arrayDimensions;
    public ArrayList nameParts = new ArrayList();

    public ZKMScriptASTQualifiedType() {
        super(215);
    }

    private static void staticInit() {
        primitiveDescriptors = ZKMUtils.createHashMap(23);
        primitiveDescriptors.put("byte", "B");
        primitiveDescriptors.put("char", "C");
        primitiveDescriptors.put("double", "D");
        primitiveDescriptors.put("float", "F");
        primitiveDescriptors.put("int", "I");
        primitiveDescriptors.put("long", "J");
        primitiveDescriptors.put("short", "S");
        primitiveDescriptors.put("boolean", "Z");
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        TypeTextHolder typeTextHolder = (TypeTextHolder) zkmScriptNode;
        typeTextHolder.setTypeText(this.toDescriptor());
    }

    public void incrementArrayDimensions() {
        this.arrayDimensions++;
    }

    public String toDescriptor() {
        StringBuilder stringBuilder = new StringBuilder();
        int count = this.nameParts.size();
        if (count != 0) {
            int index = 0;
            int bd = index;

            for (int i = this.arrayDimensions; bd < i; i = this.arrayDimensions) {
                stringBuilder.append("[");
                bd = ++index;
            }

            if (count == 1) {
                String text = (String) this.nameParts.get(0);
                String text2 = (String) primitiveDescriptors.get(text);
                if (text2 != null) {
                    stringBuilder.append(text2);
                } else {
                    stringBuilder.append("L");
                    stringBuilder.append(text);
                    stringBuilder.append(";");
                }
            } else {
                stringBuilder.append("L");

                for (int i = 0; i < count; i++) {
                    String text3 = (String) this.nameParts.get(i);
                    if (i > 0) {
                        stringBuilder.append("/");
                    }

                    stringBuilder.append(text3);
                }

                stringBuilder.append(";");
            }
        }

        return stringBuilder.toString();
    }

    public void addNamePart(Object context) {
        this.nameParts.add(context);
    }
}
