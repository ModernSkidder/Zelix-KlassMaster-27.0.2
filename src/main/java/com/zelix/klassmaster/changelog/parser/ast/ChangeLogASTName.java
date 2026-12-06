package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogNameHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ChangeLogASTName extends ChangeLogValueNode {
    public ChangeLogASTName() {
        super(33);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        ChangeLogNameHolder changeLogNameHolder = (ChangeLogNameHolder) changeLogNode;
        String value3 = this.getValue();
        changeLogNameHolder.setParsedName(value3);
    }
}
