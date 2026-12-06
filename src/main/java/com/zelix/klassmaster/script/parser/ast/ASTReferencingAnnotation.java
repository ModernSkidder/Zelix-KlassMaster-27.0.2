package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTReferencingAnnotation extends ZKMScriptSimpleNode implements TypeTextHolder {
    public String annotationTypeName;

    public ASTReferencingAnnotation() {
        super(179);
    }

    @Override
    public void setTypeText(Object context) {
        this.annotationTypeName = (String) context;
    }

    @Override
    public void execute(Object astRenameFilterParameter, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetNumChildren();
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) astRenameFilterParameter;
        if (this.annotationTypeName != null) {
            renameFilterParameter.setReferencingAnnotation(this.annotationTypeName);
        }
    }
}
