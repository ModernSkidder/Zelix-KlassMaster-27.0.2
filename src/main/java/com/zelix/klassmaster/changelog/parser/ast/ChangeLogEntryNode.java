package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class ChangeLogEntryNode extends ChangeLogSimpleNode {
    public AbstractChangeLog changeLog;

    public ChangeLogEntryNode(int value) {
        super(value);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int bd, int index, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        this.changeLog = abstractChangeLog;
        int count = this.jjtGetNumChildren();
        this.beginEntry(abstractChangeLog, count);
        int bc = 0;

        while (bc < count) {
            this.jjtGetChild(bc).interpret(this, 30872, 34067, 41973, abstractChangeLog);
            if (index > 0) {
                bc++;
            }
        }

        this.applyToChangeLog(abstractChangeLog);
    }

    public abstract void applyToChangeLog(Object context) throws ZKMException, IOException;

    public abstract void beginEntry(Object context, Object context2);
}
