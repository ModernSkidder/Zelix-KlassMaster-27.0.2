package com.zelix.klassmaster.proguard.config.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardNameReceiver;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigSimpleNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ASTMethodSpecification extends ProGuardConfigSimpleNode implements ProGuardNameReceiver {
    public String methodName;
    public String returnType;
    public List argumentTypes = new ArrayList();

    public ASTMethodSpecification() {
        super(78);
    }

    public void setReturnType(String text) {
        this.returnType = text;
    }

    @Override
    public void setName(String text) {
        this.methodName = text;
    }

    public void setArgumentTypes(List list1) {
        this.argumentTypes = list1;
    }

    @Override
    public final void translate(Object context, Object proGuardConfigTranslator2) throws ZKMException, IOException {
        ProGuardConfigTranslator proGuardConfigTranslator = (ProGuardConfigTranslator) proGuardConfigTranslator2;

        for (int i = 0; i < this.jjtGetNumChildren(); i++) {
            this.jjtGetChild(i).translate(this, proGuardConfigTranslator);
        }

        ASTMemberSpecification production6 = (ASTMemberSpecification) this.jjtGetParent();
        production6.markAsMethod();
        production6.setName(this.methodName);
        production6.setArgumentTypes(this.argumentTypes);
    }
}
