package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTParameterChangeLookupData extends ChangeLogSimpleNode implements ChangeLogNameHolder {
    public String parameterChangeLookupData;

    public ASTParameterChangeLookupData() {
        super(20);
    }

    @Override
    public void setParsedName(Object context) {
        this.parameterChangeLookupData = (String) context;
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int index, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        ChangeLogSimpleNode.getOpaqueStrings();
        int count = this.jjtGetNumChildren();
        int bc = 0;

        while (bc < count) {
            if (index > 0) {
                this.jjtGetChild(bc).interpret(this, 30872, 34067, 41973, abstractChangeLog);
                bc++;
            }
        }

        ((ChangeLogASTMethodNameChange) changeLogNode).setParameterChangeLookupData(this.parameterChangeLookupData);
    }
}
