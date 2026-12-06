package com.zelix.klassmaster.changelog.parser.ast;

public class ASTOldPackageName extends ChangeLogNameNode {
    public ASTOldPackageName() {
        super(9);
    }

    @Override
    public void passNameToParent(Object astPackageChange) {
        ((ASTPackageChange) astPackageChange).setOldPackageName(super.name);
    }
}
