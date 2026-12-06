package com.zelix.klassmaster.changelog.parser.ast;

public class ASTNewPackageName extends ChangeLogNameNode {
    public ASTNewPackageName() {
        super(10);
    }

    @Override
    public void passNameToParent(Object astPackageChange) {
        ((ASTPackageChange) astPackageChange).setNewPackageName(super.name);
    }
}
