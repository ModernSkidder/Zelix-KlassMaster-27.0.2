package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.TypeNameSetter;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTFieldType extends ChangeLogSimpleNode implements TypeNameSetter {
    public String typeName;

    public ASTFieldType() {
        super(28);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int index, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        int count = this.jjtGetNumChildren();
        int bc = 0;

        while (bc < count) {
            this.jjtGetChild(bc).interpret(this, 30872, 34067, 41973, abstractChangeLog);
            if (index > 0) {
                bc++;
            }
        }

        ((ChangeLogASTFieldNameChange) changeLogNode).setFieldType(this.typeName);
    }

    @Override
    public void setTypeName(Object context) {
        this.typeName = (String) context;
    }
}
