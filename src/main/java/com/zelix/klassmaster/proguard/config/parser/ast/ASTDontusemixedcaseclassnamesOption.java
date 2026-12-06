package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTDontusemixedcaseclassnamesOption extends ProGuardOptionNode {
    private static final String OPTION_NAME = "-dontusemixedcaseclassnames";

    public ASTDontusemixedcaseclassnamesOption() {
        super(44);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).setDontUseMixedCaseClassNames();
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
