package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingNameSetter;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

import java.util.ArrayList;
import java.util.List;

public class ProGuardMappingASTMethodArguments extends ProGuardMappingSimpleNode implements ProGuardMappingNameSetter {
    public List argumentTypes = new ArrayList();

    public ProGuardMappingASTMethodArguments() {
        super(12);
    }

    @Override
    public void acceptTypeName(Object context) {
        this.argumentTypes.add(context);
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
        ((ProGuardMappingASTMethodSignature) proGuardMappingNode).setArgumentTypes(this.argumentTypes);
    }
}
