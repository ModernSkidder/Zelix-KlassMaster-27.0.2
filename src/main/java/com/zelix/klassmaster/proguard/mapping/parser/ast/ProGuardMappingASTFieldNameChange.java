package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingNameSetter;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.ProGuardMemberChangeApplier;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;

public class ProGuardMappingASTFieldNameChange extends ProGuardNameChangeNode
        implements ProGuardMappingNameSetter, ProGuardMemberChangeApplier {
    public String fieldType;

    public ProGuardMappingASTFieldNameChange() {
        super(3);
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
    }

    @Override
    public void acceptTypeName(Object context) {
        this.fieldType = (String) context;
    }

    @Override
    public void applyMemberChange(String text, ProGuardMappingTranslator proGuardMappingTranslator) {
        proGuardMappingTranslator.addFieldMapping(text, this.fieldType, super.oldName, super.newName);
    }
}
