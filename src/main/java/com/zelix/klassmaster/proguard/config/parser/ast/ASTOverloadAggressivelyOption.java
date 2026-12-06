package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTOverloadAggressivelyOption extends ProGuardOptionNode {
    private static final String OPTION_NAME = "-overloadaggressively";

    public ASTOverloadAggressivelyOption() {
        super(42);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).setOverloadAggressively();
    }
}
