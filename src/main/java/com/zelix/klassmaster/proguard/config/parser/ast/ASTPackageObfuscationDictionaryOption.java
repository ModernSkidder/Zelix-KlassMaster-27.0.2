package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTPackageObfuscationDictionaryOption extends ProGuardOptionNode {
    private static final String OPTION_NAME = "-packageobfuscationdictionary";

    public ASTPackageObfuscationDictionaryOption() {
        super(41);
    }

    @Override
    public String getOptionName() {
        return OPTION_NAME;
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        if (this.jjtGetNumChildren() > 0) {
            String value = ((ASTQuote122Clause) this.jjtGetChild(0)).getValue();
            proGuardConfigTranslator.setPackageObfuscationDictionary(value);
        }
    }
}
