package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.TypeTextHolder;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;
import java.util.Vector;

public class ASTThrowsClause extends ZKMScriptSimpleNode implements TypeTextHolder {
    public Vector exceptionTypeNames = new Vector();

    public ASTThrowsClause() {
        super(155);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }

        MethodSpecifierChildNode methodSpecifierChildNode = (MethodSpecifierChildNode) zkmScriptNode;
        int bc = 0;
        int bd = 0;

        for (Vector vector = this.exceptionTypeNames; bd < vector.size(); vector = this.exceptionTypeNames) {
            methodSpecifierChildNode.addThrownException((String) this.exceptionTypeNames.elementAt(bc));
            bd = ++bc;
        }
    }

    @Override
    public void setTypeText(Object context) {
        this.exceptionTypeNames.addElement(context);
    }
}
