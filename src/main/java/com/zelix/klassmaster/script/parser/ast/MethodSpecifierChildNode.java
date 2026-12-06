package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.MemberSpecCollector;

public abstract class MethodSpecifierChildNode extends MethodSignatureNodeBase {
    public ASTComplexMethodSpecifier methodSpecifier;

    public MethodSpecifierChildNode(int value) {
        super(value);
    }

    public void addThrownException(String text) {
        ((MemberSpecCollector) this.jjtGetParent()).addParameterType(text);
    }

    public void setMethodSpecifier(ASTComplexMethodSpecifier complexMethodSpecifier) {
        this.methodSpecifier = complexMethodSpecifier;
    }
}
