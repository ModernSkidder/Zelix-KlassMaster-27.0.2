package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardClassNameClause;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTAtClause extends ProGuardConfigSimpleNode implements ProGuardNameReceiver {
    public String annotationName;

    public ASTAtClause() {
        super(80);
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;
        ((ASTClassNamePattern) this.jjtGetChild(0)).translate(this, proGuardConfigTranslator);
        ((ProGuardClassNameClause) this.jjtGetParent()).setAnnotationName(this.annotationName);
    }

    @Override
    public void setName(String text) {
        this.annotationName = text;
    }
}
