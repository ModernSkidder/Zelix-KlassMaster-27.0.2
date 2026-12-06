package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.util.ArrayEnumeration;

import java.util.Enumeration;

public abstract class ParameterListStatement extends ParameterListStatementBase {
    public ParameterListStatement(int value) {
        super(value);
    }

    public final Enumeration getRenameFilterParameters() {
        int count = super.parameters.size();
        ASTRenameFilterParameter[] renameFilterParameters = new ASTRenameFilterParameter[count];

        for (int i = 0; i < count; i++) {
            renameFilterParameters[i] = (ASTRenameFilterParameter) super.parameters.get(i);
        }

        return new ArrayEnumeration(renameFilterParameters);
    }
}
