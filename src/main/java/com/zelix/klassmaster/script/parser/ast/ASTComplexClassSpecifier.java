package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AccessFlagsSpec;
import com.zelix.klassmaster.obfuscator.exclude.ClassNamePattern;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;

public class ASTComplexClassSpecifier extends NameMatchingSpecifierNode implements ClassNamePattern {
    private static final String MEMBERS_SUFFIX = " +";
    public boolean includesMembers;
    public boolean excludesClassName;

    public ASTComplexClassSpecifier() {
        super(195);
    }

    @Override
    public boolean hasCaretTag() {
        return this.excludesClassName;
    }

    @Override
    public String getNamePattern() {
        return ((QualifiedNameMatcher) this.jjtGetChild(0)).getSpecText();
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        if (zkmScriptNode instanceof ASTRenameFilterParameter) {
            ((ASTRenameFilterParameter) zkmScriptNode).setClassNamePattern(this);
        }
    }

    @Override
    public boolean isLiteralName() {
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        return qualifiedNameMatcher instanceof ASTClassName ? ((ASTClassName) qualifiedNameMatcher).isExactName() : false;
    }

    @Override
    public boolean hasPlusTag() {
        return this.includesMembers;
    }

    public void setExcludesClassName() {
        this.excludesClassName = true;
    }

    public void setIncludesMembers() {
        this.includesMembers = true;
    }

    @Override
    public double computeSpecificity(Object accessFlagsSpec, Object astComplexAnnotationSpecifier) {
        ASTComplexAnnotationSpecifier complexAnnotationSpecifier = (ASTComplexAnnotationSpecifier) astComplexAnnotationSpecifier;
        AccessFlagsSpec accessFlagsSpec1 = (AccessFlagsSpec) accessFlagsSpec;
        double number = 1.0;
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        if (qualifiedNameMatcher instanceof ASTClassName) {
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
                number *= 0.5;
            } else if (accessFlagsSpec1.isPackageRequired()) {
                number *= 0.5;
            }

            if (accessFlagsSpec1.isFinalRequired()) {
                number *= 0.1;
            }

            if (accessFlagsSpec1.isInterfaceRequired()) {
                number *= 0.1;
            } else if (accessFlagsSpec1.isAbstractRequired()) {
                number *= 0.1;
            }
        }

        if (complexAnnotationSpecifier != null) {
            number *= 0.1;
        }

        return number;
    }

    @Override
    public String getSpecText() {
        StringBuilder stringBuilder = new StringBuilder();
        String specText = ((QualifiedNameMatcher) this.jjtGetChild(0)).getSpecText();
        stringBuilder = stringBuilder.append(specText);
        specText = this.excludesClassName ? "^" : "";

        return stringBuilder.append(specText).append(this.includesMembers ? MEMBERS_SUFFIX : "").toString();
    }
}
