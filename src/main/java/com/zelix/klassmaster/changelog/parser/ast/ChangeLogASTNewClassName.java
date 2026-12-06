package com.zelix.klassmaster.changelog.parser.ast;

public class ChangeLogASTNewClassName extends ChangeLogNameNode {
    public ChangeLogASTNewClassName() {
        super(12);
    }

    @Override
    public void passNameToParent(Object astClassChange) {
        ((ASTClassChange) astClassChange).setNewClassName(super.name);
    }
}
