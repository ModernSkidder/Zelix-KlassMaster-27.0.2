package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public class ASTIncludeOption extends ProGuardOptionNode {
    public ASTIncludeOption() {
        super(2);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator) throws ZKMException, IOException {
        ((ProGuardConfigTranslator) proGuardConfigTranslator)
                .logSeriousError_v(
                        "ProGuard command '"
                                + this.getOptionName()
                                + "' should have already been expanded : '"
                                + (this.jjtGetNumChildren() > 0 ? ((ASTQuote122Clause) this.jjtGetChild(0)).getValue() : "")
                                + "'"
                );
    }

    @Override
    public String getOptionName() {
        return "-include";
    }
}
