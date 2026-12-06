package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardClassNameClause;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ProGuardConfigASTExtendsClause extends ProGuardConfigSimpleNode
        implements ProGuardClassNameClause, ProGuardNameReceiver {
    public String annotationName;
    public String className;

    public ProGuardConfigASTExtendsClause() {
        super(81);
    }

    @Override
    public void setAnnotationName(String text) {
        this.annotationName = text;
    }

    @Override
    public void setName(String text) {
        this.className = text;
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ASTLbraceClause lbraceClause = (ASTLbraceClause) this.jjtGetParent();
        lbraceClause.setExtendsClassName(this.className, proGuardConfigTranslator);
        lbraceClause.setExtendsAnnotation(this.annotationName, proGuardConfigTranslator);
    }
}
