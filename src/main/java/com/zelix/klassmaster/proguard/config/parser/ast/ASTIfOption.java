package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;

import java.io.IOException;

public class ASTIfOption extends ProGuardClassSpecification {
    private static final String OPTION_NAME = "-if";

    public ASTIfOption() {
        super(13);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }

    @Override
    public boolean appliesToClass() {
        return false;
    }

    @Override
    public boolean requiresMatchingMembers() {
        return false;
    }

    public ASTLbraceClause getClassSpecClause() {
        return (ASTLbraceClause) this.jjtGetChild(0);
    }

    @Override
    public void translateOption(Object context) throws ZKMException, IOException {
        ASTLbraceClause lbraceClause = (ASTLbraceClause) this.jjtGetChild(0);
    }

    @Override
    public void translate(Object proGuardConfigNode2, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
    }
}
