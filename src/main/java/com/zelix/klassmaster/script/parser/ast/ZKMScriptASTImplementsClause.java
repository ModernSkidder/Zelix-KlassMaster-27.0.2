package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.util.ArrayList;

public class ZKMScriptASTImplementsClause extends ZKMScriptSimpleNode implements TypeTextHolder {
    public ArrayList interfaceNames = new ArrayList();

    public ZKMScriptASTImplementsClause() {
        super(154);
    }

    @Override
    public void setTypeText(Object context) {
        this.interfaceNames.add(context);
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
        int bc = 0;
        int be = 0;

        for (ArrayList arrayList = this.interfaceNames; be < arrayList.size(); arrayList = this.interfaceNames) {
            renameFilterParameter.addImplementsName((String) this.interfaceNames.get(bc));
            be = ++bc;
        }

        boolean flag = false;

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode1 = this.jjtGetChild(i);
            if (zkmScriptNode1 instanceof ASTComplexAnnotationSpecifier) {
                renameFilterParameter.addImplementsAnnotation((ASTComplexAnnotationSpecifier) zkmScriptNode1);
                flag = true;
            } else if (zkmScriptNode1 instanceof ASTQualifiedClassName) {
                if (!flag) {
                    renameFilterParameter.addImplementsAnnotation(null);
                }

                flag = false;
            }
        }
    }
}
