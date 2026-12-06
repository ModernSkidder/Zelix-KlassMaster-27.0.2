package com.zelix.klassmaster.changelog.parser.ast;

public class ASTFlowObfuscationPackageName extends ChangeLogNameNode {
    public ASTFlowObfuscationPackageName() {
        super(45);
    }

    @Override
    public void passNameToParent(Object astPackageFlowObfuscationData) {
        ((ASTPackageFlowObfuscationData) astPackageFlowObfuscationData).setPackageName(super.name);
    }
}
