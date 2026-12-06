package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardWildcardConverter;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ASTKeepAttributesOption extends ProGuardOptionNode {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public List attributeNames = new ArrayList();

    public ASTKeepAttributesOption() {
        super(48);
    }

    private static void staticInit() {}

    @Override
    public String getOptionName() {
        return "-keepattributes";
    }

    public void addAttributeName(Object context) {
        this.attributeNames.add(context);
    }

    @Override
    public void translateOption(Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        Iterator iterator = this.attributeNames.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            if (text.charAt(0) == '!') {
                proGuardConfigTranslator.logWarning("Negated attribute in ProGuard not supported : '" + text + "'");
            } else {
                text = ProGuardWildcardConverter.collapseWildcards(text);
                text = ZKMStringUtils.replaceAll(text, "?", "[a-zA-Z]");
                text = ZKMStringUtils.replaceAll(text, "*", "[a-zA-Z]*");
                proGuardConfigTranslator.addKeepAttributePattern(text);
            }
        }
    }
}
