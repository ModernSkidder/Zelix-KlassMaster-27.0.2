package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingNameHolder;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

import java.util.ArrayList;
import java.util.List;

public class ProGuardMappingASTNameList extends ProGuardMappingSimpleNode implements ProGuardMappingNameHolder {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public List nameParts = new ArrayList();

    public ProGuardMappingASTNameList() {
        super(10);
    }

    private static void staticInit() {}

    @Override
    public void acceptName(Object context) {
        this.nameParts.add(context);
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
        ProGuardMappingNameHolder proGuardMappingNameHolder = (ProGuardMappingNameHolder) proGuardMappingNode;
        int count = this.nameParts.size();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < count; i++) {
            stringBuilder.append((String) this.nameParts.get(i));
            if (i < count - 1) {
                stringBuilder.append('.');
            }
        }

        proGuardMappingNameHolder.acceptName(stringBuilder.toString());
    }
}
