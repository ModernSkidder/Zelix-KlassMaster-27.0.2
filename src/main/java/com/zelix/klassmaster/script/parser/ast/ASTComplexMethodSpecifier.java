package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AccessFlagsSpec;
import com.zelix.klassmaster.obfuscator.exclude.MethodArgsPattern;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;

import java.io.IOException;

public class ASTComplexMethodSpecifier extends NameMatchingSpecifierNode {
    public ASTComplexMethodSpecifier() {
        super(209);
    }

    @Override
    public boolean isLiteralName() {
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        return qualifiedNameMatcher instanceof ZKMScriptASTMethodName ? ((ZKMScriptASTMethodName) qualifiedNameMatcher).isExactName() : false;
    }

    public double estimateMatchFraction(AccessFlagsSpec accessFlagsSpec1, MethodArgsPattern methodArgsPattern1,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) {
        double number = 1.0;
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        if (qualifiedNameMatcher instanceof ZKMScriptASTMethodName) {
            String specText = qualifiedNameMatcher.getSpecText();
            if (specText != null && !ASTRenameFilterParameter.isAnyWildcard(specText)) {
                if (!ASTRenameFilterParameter.containsWildcard(specText)) {
                    number *= 0.1;
                } else {
                    number *= 0.5;
                }
            }

            if (methodArgsPattern1 != null && !methodArgsPattern1.isAnyArgs()) {
                number *= 0.1;
            }
        }

        if (accessFlagsSpec1 != null) {
            if (accessFlagsSpec1.isPublicRequired()) {
                number *= 0.25;
            } else if (accessFlagsSpec1.isPackageRequired()) {
                number *= 0.25;
            } else if (accessFlagsSpec1.isProtectedRequired()) {
                number *= 0.25;
            } else if (accessFlagsSpec1.isPrivateRequired()) {
                number *= 0.25;
            }

            if (accessFlagsSpec1.isStaticRequired()) {
                number *= 0.15;
            }

            if (accessFlagsSpec1.isFinalRequired()) {
                number *= 0.2;
            } else if (accessFlagsSpec1.isAbstractRequired()) {
                number *= 0.2;
            }

            if (accessFlagsSpec1.isNativeRequired()) {
                number *= 0.01;
            }

            if (accessFlagsSpec1.isSynchronizedRequired()) {
                number *= 0.1;
            }
        }

        if (complexAnnotationSpecifier != null) {
            number *= 0.1;
        }

        return number;
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        if (super.parent instanceof MethodSpecifierChildNode) {
            ((MethodSpecifierChildNode) super.parent).setMethodSpecifier(this);
        }
    }
}
