package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingNameSetter;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

import java.util.ArrayList;
import java.util.List;

public class ProGuardMappingASTQualifiedType extends ProGuardMappingSimpleNode {
    private static String arraySuffix;
    private static long separatorCharCode;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public int arrayDimensions;
    public List nameParts = new ArrayList();

    public ProGuardMappingASTQualifiedType() {
        super(13);
    }

    private static void staticInit() {
        arraySuffix = "[]";
        separatorCharCode = 2516668711662780462L;
    }

    public void addNamePart(Object context) {
        this.nameParts.add(context);
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
        ProGuardMappingNameSetter proGuardMappingNameSetter = (ProGuardMappingNameSetter) proGuardMappingNode;
        StringBuilder stringBuilder = new StringBuilder();
        int count = this.nameParts.size();

        for (int i = 0; i < count; i++) {
            String text = (String) this.nameParts.get(i);
            stringBuilder.append(text);
            if (i < count - 1) {
                stringBuilder.append((char) ((int) separatorCharCode));
            }
        }

        for (int i = 0; i < this.arrayDimensions; i++) {
            stringBuilder.append(arraySuffix);
        }

        proGuardMappingNameSetter.acceptTypeName(stringBuilder.toString());
    }

    public void incrementArrayDimensions() {
        this.arrayDimensions++;
    }
}
