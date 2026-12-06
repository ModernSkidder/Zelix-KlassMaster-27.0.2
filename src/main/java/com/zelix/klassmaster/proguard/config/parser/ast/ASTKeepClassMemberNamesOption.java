package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigNode;

import java.io.IOException;

public class ASTKeepClassMemberNamesOption extends ProGuardKeepOptionBase {
    public ASTKeepClassMemberNamesOption() {
        super(19);
    }

    @Override
    public boolean appliesToClass() {
        return false;
    }

    @Override
    public final void translate(Object proGuardConfigNode2,
            Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ProGuardConfigNode proGuardConfigNode = (ProGuardConfigNode) proGuardConfigNode2;
        this.addItem("allowshrinking");
        super.translate(proGuardConfigNode, proGuardConfigTranslator);
    }

    @Override
    public String getOptionName() {
        return "-keepclassmembernames";
    }

    @Override
    public boolean requiresMatchingMembers() {
        return false;
    }
}
