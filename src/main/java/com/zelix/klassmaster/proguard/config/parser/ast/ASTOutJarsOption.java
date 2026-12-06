package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;

import java.io.IOException;
import java.util.Set;

public class ASTOutJarsOption extends ProGuardOptionNode {
    public ASTOutJarsOption() {
        super(4);
    }

    @Override
    public String getOptionName() {
        return "-outjars";
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ASTTildeClause tildeClause = (ASTTildeClause) this.jjtGetChild(i);
            Set set1 = tildeClause.getPaths();
            proGuardConfigTranslator.addOutputArchives(set1);
            if (tildeClause.hasFileFilters()) {
                proGuardConfigTranslator.logWarning(
                        "Filters not supported in ProGuard '" + this.getOptionName() + "' command : '" + tildeClause.buildClassPathText() + "'"
                );
            }
        }
    }
}
