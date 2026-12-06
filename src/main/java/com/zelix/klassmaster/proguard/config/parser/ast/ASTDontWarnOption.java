package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.NamePatternEntry;
import com.zelix.klassmaster.proguard.ProGuardClassNameListOwner;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardWildcardConverter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ASTDontWarnOption extends ProGuardOptionNode implements ProGuardClassNameListOwner {
    public List classNamePatterns = new ArrayList();

    public ASTDontWarnOption() {
        super(60);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        if (this.classNamePatterns.size() == 0) {
            proGuardConfigTranslator.addIgnoreMissingReference("*.* +");
        } else {
            Iterator iterator = this.classNamePatterns.iterator();

            while (iterator.hasNext()) {
                NamePatternEntry namePatternEntry = (NamePatternEntry) iterator.next();
                if (!namePatternEntry.getPattern().equals("module-info")) {
                    proGuardConfigTranslator.addIgnoreMissingReference(namePatternEntry.getPattern() + " +");
                }
            }
        }
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ProGuardConfigOptionBase proGuardConfigOptionBase = this.getPreviousOption();
        if (proGuardConfigOptionBase != null && proGuardConfigOptionBase instanceof ASTIfOption) {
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

        Iterator iterator = this.classNamePatterns.iterator();

        while (iterator.hasNext()) {
            NamePatternEntry namePatternEntry = (NamePatternEntry) iterator.next();
            if (namePatternEntry.isNegated()) {
                proGuardConfigTranslator.logWarning(
                        "ProGuard negated class specification '!"
                                + namePatternEntry.getPattern()
                                + "' is not supported in '"
                                + this.getOptionName()
                                + "' at line "
                                + this.getLineNumber()
                                + "."
                );
                iterator.remove();
            } else {
                String pattern = ProGuardWildcardConverter.convertClassPattern(namePatternEntry.getPattern());
                namePatternEntry.setPattern(pattern);
            }
        }

        proGuardConfigTranslator.getMessageCount();
        proGuardConfigTranslator.getWarningCount();
        proGuardConfigTranslator.getErrorCount();
        this.translateOption(proGuardConfigTranslator);
    }

    @Override
    public String getOptionName() {
        return "-dontwarn";
    }

    @Override
    public void addClassNamePattern(Object context) {
        this.classNamePatterns.add(context);
    }
}
