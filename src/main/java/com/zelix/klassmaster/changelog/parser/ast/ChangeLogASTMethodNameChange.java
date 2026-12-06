package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTMethodNameChange extends ChangeLogModifierNode {
    public String oldArgumentTypes;
    public String parameterChangeLookupData;
    public String returnType;
    public boolean parametersObfuscated;
    public String newMethodName;
    public String parameterChangeData;
    public String newArgumentTypes;
    public String oldMethodName;

    public ChangeLogASTMethodNameChange() {
        super(17);
    }

    public void setParameterChangeData(String text) {
        this.parameterChangeData = text;
    }

    public void setParameterChangeLookupData(String text) {
        this.parameterChangeLookupData = text;
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int be, int bf,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).interpret(this, 30872, 34067, 41973, abstractChangeLog);
        }

        if (this.newMethodName == null) {
            this.newMethodName = this.oldMethodName;
        }

        ASTClassChange classChange = (ASTClassChange) changeLogNode;
        String text = this.oldMethodName;
        String text2 = this.oldArgumentTypes;
        String text3 = this.returnType;
        int modifiers = this.getModifiers();
        String text4 = this.newMethodName;
        String text5 = this.newArgumentTypes;
        boolean parametersObfuscated = this.parametersObfuscated;
        String text6 = this.parameterChangeData;
        String text7 = this.parameterChangeLookupData;
        Boolean boolean2 = this.isManufactured();
        String text8 = text7;
        String text9 = text6;
        Boolean boolean1 = parametersObfuscated;
        String text10 = text5;
        String text11 = text4;
        classChange.addMethodChange(text, text2, text3, modifiers, text11, text10, boolean1, text9, text8, boolean2);
    }

    public void setNewMethodName(String text) {
        this.newMethodName = text;
    }

    public void setNewSignature(String text, String text2, boolean parametersObfuscated) {
        if (this.newMethodName == null) {
            this.newMethodName = text;
            this.newArgumentTypes = text2;
            this.parametersObfuscated = parametersObfuscated;
        } else {
            this.parametersObfuscated = parametersObfuscated;
        }
    }

    public void setOldSignature(String text, String text2) {
        this.oldMethodName = text;
        this.oldArgumentTypes = text2;
    }

    public void setReturnType(String text) {
        this.returnType = text;
    }
}
