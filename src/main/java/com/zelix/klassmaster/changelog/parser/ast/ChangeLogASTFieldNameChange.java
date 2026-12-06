package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTFieldNameChange extends ChangeLogModifierNode {
    public String fieldType;
    public String oldFieldName;
    public String newFieldName;

    public ChangeLogASTFieldNameChange() {
        super(14);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int be, int index,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        if (abstractChangeLog.acceptsFieldChanges()) {
            int count = this.jjtGetNumChildren();
            int bc = 0;

            while (bc < count) {
                ChangeLogNode changeLogNode1 = this.jjtGetChild(bc);
                if (index > 0) {
                    changeLogNode1.interpret(this, 30872, 34067, 41973, abstractChangeLog);
                    bc++;
                }
            }

            if (this.newFieldName == null) {
                this.newFieldName = this.oldFieldName;
            }

            ((ASTClassChange) changeLogNode).addFieldChange(this.newFieldName, this.oldFieldName, this.fieldType, this.getModifiers());
        }
    }

    public void setFieldType(String text) {
        this.fieldType = text;
    }

    public void setOldFieldName(String text) {
        this.oldFieldName = text;
    }

    public void setNewFieldName(String text) {
        this.newFieldName = text;
    }
}
