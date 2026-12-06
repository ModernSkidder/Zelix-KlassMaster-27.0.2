package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardFilterReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTFilterSpecification extends ProGuardConfigSimpleNode implements ProGuardFilterReceiver {
    public ASTFilterSpecification() {
        super(71);
    }

    @Override
    public boolean addArchiveFilter(Object context) {
        String text = (String) context;
        return ((ASTTildeClause) this.jjtGetParent()).addArchiveFilter(text);
    }

    @Override
    public void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }
    }

    @Override
    public boolean addFileFilter(Object context) {
        String text = (String) context;
        return ((ASTTildeClause) this.jjtGetParent()).addFileFilter(text);
    }
}
