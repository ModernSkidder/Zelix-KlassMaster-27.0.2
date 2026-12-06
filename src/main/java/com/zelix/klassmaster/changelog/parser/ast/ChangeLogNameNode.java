package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class ChangeLogNameNode extends ChangeLogSimpleNode implements ChangeLogNameHolder {
    public String name;

    public ChangeLogNameNode(int value) {
        super(value);
    }

    @Override
    public void setParsedName(Object context) {
        this.name = (String) context;
    }

    public abstract void passNameToParent(Object context);

    @Override
    public final void interpret(ChangeLogNode changeLogNode, int bd, int index, int be,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        String[] strings1 = ChangeLogSimpleNode.getOpaqueStrings();
        int count = this.jjtGetNumChildren();
        String[] strings = strings1;
        int bc = 0;

        while (true) {
            if (bc < count) {
                if (index >= 0) {
                    this.jjtGetChild(bc).interpret(this, 30872, 34067, 41973, abstractChangeLog);
                    bc++;
                    continue;
                }

                this.passNameToParent(strings[1]);
                break;
            }

            this.passNameToParent(changeLogNode);
            break;
        }
    }
}
