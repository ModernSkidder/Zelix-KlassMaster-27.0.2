package com.zelix.klassmaster.proguard.mapping.parser.ast;

import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.ProGuardMemberChangeApplier;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingNode;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingSimpleNode;

public class ASTClassBlock extends ProGuardMappingSimpleNode {
    public ASTClassBlock() {
        super(1);
    }

    @Override
    public void translate(Object proGuardMappingNode2, ProGuardMappingTranslator proGuardMappingTranslator) {
        ProGuardMappingNode proGuardMappingNode = (ProGuardMappingNode) proGuardMappingNode2;
        super.translate(proGuardMappingNode, proGuardMappingTranslator);
        int count = this.jjtGetNumChildren();
        ASTClassNameChange classNameChange = (ASTClassNameChange) this.jjtGetChild(0);
        String oldName = classNameChange.getOldName();
        proGuardMappingTranslator.addClassMapping(classNameChange.getOldName(), classNameChange.getNewName());

        for (int i = 1; i < count; i++) {
            ((ProGuardMemberChangeApplier) this.jjtGetChild(i)).applyMemberChange(oldName, proGuardMappingTranslator);
        }
    }
}
