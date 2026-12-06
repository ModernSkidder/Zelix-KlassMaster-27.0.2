package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTKeepParameterNamesOption extends ProGuardOptionNode {
    private static final String OPTION_NAME = "-keepparameternames";

    public ASTKeepParameterNamesOption() {
        super(49);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).setKeepParameterNames();
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }
}
