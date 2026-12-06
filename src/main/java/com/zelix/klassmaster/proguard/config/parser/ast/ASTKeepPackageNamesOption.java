package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardWildcardConverter;

import java.io.IOException;

public class ASTKeepPackageNamesOption extends ProGuardOptionNode {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ASTKeepPackageNamesOption() {
        super(45);
    }

    private static void staticInit() {}

    @Override
    public String getOptionName() {
        return "-keeppackagenames";
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        int count = this.jjtGetNumChildren();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                String value = ((ASTQuote122Clause) this.jjtGetChild(i)).getValue();
                String text = "";
                String text2 = "";
                int bc;
                if ((bc = value.indexOf(":")) == -1 && (bc = value.indexOf("/")) == -1 && (bc = value.indexOf("\\")) == -1) {}

                if (bc > -1) {
                    proGuardConfigTranslator.logWarning(
                            "Package name in ProGuard '" + this.getOptionName() + "' command must not contain '" + value.charAt(bc) + "' character : '" + value + "'"
                    );
                } else {
                    if (value.charAt(0) == '!') {
                        value = value.substring(1);
                        text = "!(";
                        text2 = ")";
                    }

                    String text3 = ProGuardWildcardConverter.convertPackagePattern(value);
                    proGuardConfigTranslator.addExclude(text + text3 + text2);
                }
            }
        } else {
            proGuardConfigTranslator.addExclude("*.");
        }
    }
}
