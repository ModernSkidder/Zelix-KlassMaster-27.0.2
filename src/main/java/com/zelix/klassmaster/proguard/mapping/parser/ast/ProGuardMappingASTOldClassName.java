package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingNameHolder;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

public class ProGuardMappingASTOldClassName extends ProGuardMappingSimpleNode implements ProGuardMappingNameHolder {
    public String oldClassName;

    public ProGuardMappingASTOldClassName() {
        super(5);
    }

    @Override
    public void acceptName(Object context) {
        this.oldClassName = (String) context;
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
        ((ASTClassNameChange) proGuardMappingNode).setOldName(this.oldClassName);
    }
}
