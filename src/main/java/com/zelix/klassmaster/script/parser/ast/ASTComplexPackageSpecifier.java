package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.PackagePatternSpec;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ASTComplexPackageSpecifier extends NameMatchingSpecifierNode implements PackagePatternSpec {
    public boolean includesSubpackages;
    public boolean excludesPackageName;

    public ASTComplexPackageSpecifier() {
        super(185);
    }

    @Override
    public boolean hasDotSuffix() {
        return this.includesSubpackages;
    }

    @Override
    public boolean hasCaretTag() {
        return this.excludesPackageName;
    }

    public final void setIncludesSubpackages() {
        this.includesSubpackages = true;
    }

    @Override
    public String getSpecText() {
        StringBuilder stringBuilder = new StringBuilder();
        String specText = ((QualifiedNameMatcher) this.jjtGetChild(0)).getSpecText();
        stringBuilder = stringBuilder.append(specText);
        specText = this.includesSubpackages ? "." : "";

        return stringBuilder.append(specText).append(this.excludesPackageName ? "^" : "").toString();
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        if (zkmScriptNode instanceof ASTRenameFilterParameter) {
            ((ASTRenameFilterParameter) zkmScriptNode).setPackagePattern(this);
        }
    }

    @Override
    public String getNamePattern() {
        return ((QualifiedNameMatcher) this.jjtGetChild(0)).getSpecText();
    }

    @Override
    public List getNameSegments() {
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        return qualifiedNameMatcher instanceof ASTPackageName ? ((ASTPackageName) qualifiedNameMatcher).getNameComponents() : new ArrayList();
    }

    @Override
    public boolean isLiteralName() {
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        return !this.includesSubpackages && qualifiedNameMatcher instanceof ASTPackageName ? ((ASTPackageName) qualifiedNameMatcher).isLiteralName() : false;
    }

    public final void setExcludesPackageName() {
        this.excludesPackageName = true;
    }

    @Override
    public double computeSpecificity() {
        double number = 1.0;
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        if (qualifiedNameMatcher instanceof ASTPackageName) {
            List list1 = ((ASTPackageName) qualifiedNameMatcher).getNameComponents();
            if (list1.size() > 0) {
                if (!ASTRenameFilterParameter.isAnyWildcard((String) list1.get(list1.size() - 1)) && !this.includesSubpackages) {
                    number *= 0.1;
                } else if (list1.size() > 1) {
                    number *= 0.25;
                }
            }
        }

        return number;
    }
}
