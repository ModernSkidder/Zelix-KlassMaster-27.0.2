package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTPrintMappingOption extends ProGuardOptionNode {
    public ASTPrintMappingOption() {
        super(38);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        if (this.jjtGetNumChildren() > 0) {
            String value = ((ASTQuote122Clause) this.jjtGetChild(0)).getValue();
            proGuardConfigTranslator.setPrintMapping(value);
        } else {
            proGuardConfigTranslator.setPrintMapping("ChangeLog.txt");
        }
    }

    @Override
    public String getOptionName() {
        return "-printmapping";
    }
}
