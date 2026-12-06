package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.parser.ChangeLogNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public class ASTPackageNameNotChanged extends ChangeLogSimpleNode {
    public ASTPackageNameNotChanged() {
        super(6);
    }

    @Override
    public void interpret(ChangeLogNode changeLogNode, int value, int value2, int bc,
            AbstractChangeLog abstractChangeLog) throws ZKMException, IOException {
        ((ASTPackageChange) changeLogNode).setPackageNameNotChanged();
    }
}
