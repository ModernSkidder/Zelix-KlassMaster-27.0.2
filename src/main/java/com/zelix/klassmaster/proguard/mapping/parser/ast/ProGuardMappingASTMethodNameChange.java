package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingNameSetter;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.ProGuardMemberChangeApplier;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;

import java.util.List;

public class ProGuardMappingASTMethodNameChange extends ProGuardNameChangeNode
        implements ProGuardMappingNameSetter, ProGuardMemberChangeApplier {
    public List argumentTypes;
    public String returnType;

    public ProGuardMappingASTMethodNameChange() {
        super(4);
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
    }

    @Override
    public void applyMemberChange(String text, ProGuardMappingTranslator proGuardMappingTranslator) {
        proGuardMappingTranslator.addMethodMapping(text, this.returnType, super.oldName, super.newName, this.argumentTypes);
    }

    public void setArgumentTypes(List list1) {
        this.argumentTypes = list1;
    }

    @Override
    public void acceptTypeName(Object context) {
        this.returnType = (String) context;
    }
}
