package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTVerboseOption extends ProGuardOptionNode {
    private static final String OPTION_NAME = "-verbose";

    public ASTVerboseOption() {
        super(58);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).setVerbose();
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
