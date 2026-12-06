package com.zelix.klassmaster.changelog.parser;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface ChangeLogNode {
    void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException;

    ChangeLogNode jjtGetChild(int value);

    void jjtOpen();

    void dump();

    void jjtSetParent(ChangeLogNode changeLogNode);

    void jjtClose();

    int jjtGetNumChildren();

    void jjtAddChild(ChangeLogNode changeLogNode, int value);
}
