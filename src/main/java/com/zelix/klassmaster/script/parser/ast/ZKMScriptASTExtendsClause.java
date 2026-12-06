package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ZKMScriptASTExtendsClause extends ZKMScriptSimpleNode implements TypeTextHolder {
    public String superclassName;

    public ZKMScriptASTExtendsClause() {
        super(153);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) zkmScriptNode;
        if (this.superclassName != null) {
            renameFilterParameter.setExtendsClassName(this.superclassName);
        }

        if (count > 1) {
            for (int i = 0; i < count; i++) {
                ZKMScriptNode zkmScriptNode1 = this.jjtGetChild(i);
                if (zkmScriptNode1 instanceof ASTComplexAnnotationSpecifier) {
                    renameFilterParameter.setExtendsAnnotation((ASTComplexAnnotationSpecifier) zkmScriptNode1);
                }
            }
        }
    }

    @Override
    public void setTypeText(Object context) {
        this.superclassName = (String) context;
    }
}
