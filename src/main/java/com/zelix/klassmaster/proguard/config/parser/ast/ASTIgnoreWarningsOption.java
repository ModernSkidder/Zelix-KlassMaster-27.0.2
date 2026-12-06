package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTIgnoreWarningsOption extends ProGuardOptionNode {
    public ASTIgnoreWarningsOption() {
        super(61);
    }

    @Override
    public String getOptionName() {
        return "-ignorewarnings";
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator).addIgnoreMissingReference("*.* +");
    }
}
