package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;

public abstract class ProGuardOptionNode extends ProGuardConfigOptionBase {
    public ProGuardOptionNode(int value) {
        super(value);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ProGuardConfigOptionBase proGuardConfigOptionBase = this.getPreviousOption();
        if (proGuardConfigOptionBase != null && proGuardConfigOptionBase instanceof ASTIfOption && !(this instanceof ProGuardKeepOptionBase)) {
            ASTIfOption ifOption = (ASTIfOption) proGuardConfigOptionBase;
            proGuardConfigTranslator.logError(
                    "ProGuard '"
                            + ifOption.getOptionName()
                            + "' command at line "
                            + ifOption.getLineNumber()
                            + " followed by '"
                            + this.getOptionName()
                            + "' rather than a keep command."
            );
        }

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        proGuardConfigTranslator.getMessageCount();
        proGuardConfigTranslator.getWarningCount();
        proGuardConfigTranslator.getErrorCount();
        this.translateOption(proGuardConfigTranslator);
    }
}
