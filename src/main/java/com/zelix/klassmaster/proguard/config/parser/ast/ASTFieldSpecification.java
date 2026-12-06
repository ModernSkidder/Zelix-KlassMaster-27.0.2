package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;

public class ASTFieldSpecification extends ProGuardConfigSimpleNode implements ProGuardNameReceiver {
    public String fieldType;
    public String fieldName;

    public ASTFieldSpecification() {
        super(77);
    }

    public void setFieldType(String text) {
        this.fieldType = text;
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ASTMemberSpecification production6 = (ASTMemberSpecification) this.jjtGetParent();
        production6.markAsField();
        production6.setName(this.fieldName);
        production6.setMemberType(this.fieldType);
    }

    @Override
    public void setName(String text) {
        this.fieldName = text;
    }
}
