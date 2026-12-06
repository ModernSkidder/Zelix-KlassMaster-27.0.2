package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTDontShrinkOption extends ProGuardOptionNode {
    private static final String OPTION_NAME = "-dontshrink";

    public ASTDontShrinkOption() {
        super(22);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).setDontShrink();
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
