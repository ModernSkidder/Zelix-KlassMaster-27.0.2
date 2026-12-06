package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public abstract class ChangeLogValueNode extends ChangeLogSimpleNode {
    public String value;

    public ChangeLogValueNode(int value2) {
        super(value2);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value2, int value3, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {}

    public String getValue() {
        return this.value;
    }

    public void setValue(String text) {
        this.value = text;
    }
}
