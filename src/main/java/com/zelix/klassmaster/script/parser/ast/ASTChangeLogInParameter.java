package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;
import java.util.ArrayList;

public class ASTChangeLogInParameter extends SingleValueParameterNode {
    public ArrayList fileNames = new ArrayList();
    public boolean loose = false;

    public ASTChangeLogInParameter() {
        super(95);
    }

    @Override
    public String getValue(int index) {
        if (index < this.fileNames.size()) {
            return (String) this.fileNames.get(index);
        }
        throw new IllegalArgumentException(String.valueOf(index));
    }

    @Override
    public int getValueCount() {
        return this.fileNames != null ? this.fileNames.size() : 0;
    }

    @Override
    public void execute(Object context, Object context2) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            ZKMScriptASTStringLiteral zkmScriptASTStringLiteral = (ZKMScriptASTStringLiteral) this.jjtGetChild(i);
            this.fileNames.add(zkmScriptASTStringLiteral.getValue());
        }
    }

    public void setLoose() {
        this.loose = true;
    }
}
