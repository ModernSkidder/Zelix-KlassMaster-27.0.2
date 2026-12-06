package com.zelix.klassmaster.changelog.parser.ast;

import com.zelix.klassmaster.changelog.ClassNameNodeSetter;

public class ChangeLogASTOldClassName extends ChangeLogNameNode {
    public ChangeLogASTOldClassName() {
        super(11);
    }

    @Override
    public void passNameToParent(Object classNameNodeSetter) {
        ((ClassNameNodeSetter) classNameNodeSetter).acceptClassName(super.name);
    }
}
