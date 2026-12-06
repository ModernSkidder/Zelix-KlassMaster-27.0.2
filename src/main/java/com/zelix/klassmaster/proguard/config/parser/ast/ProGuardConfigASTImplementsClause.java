package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardClassNameClause;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ProGuardConfigASTImplementsClause extends ProGuardConfigSimpleNode
        implements ProGuardClassNameClause, ProGuardNameReceiver {
    public String className;
    public String annotationName;

    public ProGuardConfigASTImplementsClause() {
        super(82);
    }

    @Override
    public void setName(String text) {
        this.className = text;
    }

    @Override
    public void setAnnotationName(String text) {
        this.annotationName = text;
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ASTLbraceClause lbraceClause = (ASTLbraceClause) this.jjtGetParent();
        lbraceClause.setImplementsClassName(this.className);
        if (this.annotationName != null) {
            lbraceClause.setImplementsAnnotation(this.annotationName, proGuardConfigTranslator);
        }
    }
}
