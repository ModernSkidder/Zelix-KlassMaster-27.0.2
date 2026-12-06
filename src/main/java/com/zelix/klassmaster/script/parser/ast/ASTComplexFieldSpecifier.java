package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AccessFlagsSpec;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;

public class ASTComplexFieldSpecifier extends NameMatchingSpecifierNode {
    public ASTComplexFieldSpecifier() {
        super(201);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        if (zkmScriptNode instanceof ASTFieldSignature) {
            ((ASTFieldSignature) zkmScriptNode).setFieldSpecifier(this);
        }
    }

    @Override
    public boolean isLiteralName() {
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        return qualifiedNameMatcher instanceof ASTFieldName ? ((ASTFieldName) qualifiedNameMatcher).isExactName() : false;
    }

    public double estimateMatchFraction(AccessFlagsSpec accessFlagsSpec1,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) {
        double number = 1.0;
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        if (qualifiedNameMatcher instanceof ASTFieldName) {
            String specText = qualifiedNameMatcher.getSpecText();
            if (specText != null && !ASTRenameFilterParameter.isAnyWildcard(specText)) {
                if (!ASTRenameFilterParameter.containsWildcard(specText)) {
                    number *= 0.1;
                } else {
                    number *= 0.5;
                }
            }
        }

        if (accessFlagsSpec1 != null) {
            if (accessFlagsSpec1.isPublicRequired()) {
                number *= 0.2;
            } else if (accessFlagsSpec1.isPackageRequired()) {
                number *= 0.25;
            } else if (accessFlagsSpec1.isProtectedRequired()) {
                number *= 0.25;
            } else if (accessFlagsSpec1.isPrivateRequired()) {
                number *= 0.25;
            }

            if (accessFlagsSpec1.isStaticRequired()) {
                number *= 0.2;
            }

            if (accessFlagsSpec1.isFinalRequired()) {
                number *= 0.2;
            } else if (accessFlagsSpec1.isVolatileRequired()) {
                number *= 0.01;
            }

            if (accessFlagsSpec1.isTransientRequired()) {
                number *= 0.01;
            }
        }

        if (complexAnnotationSpecifier != null) {
            number *= 0.1;
        }

        return number;
    }
}
