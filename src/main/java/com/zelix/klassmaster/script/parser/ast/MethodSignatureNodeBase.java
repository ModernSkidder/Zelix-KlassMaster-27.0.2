package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.obfuscator.exclude.MethodArgsPattern;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

public abstract class MethodSignatureNodeBase extends ZKMScriptSimpleNode {
    public MethodArgsPattern argsPattern;
    public ASTComplexAnnotationSpecifier[] parameterAnnotations;

    public MethodSignatureNodeBase(int value) {
        super(value);
    }

    public final void setParameterAnnotations(ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers) {
        this.parameterAnnotations = complexAnnotationSpecifiers;
    }

    public final void setArgsPattern(MethodArgsPattern methodArgsPattern1) {
        this.argsPattern = methodArgsPattern1;
    }
}
