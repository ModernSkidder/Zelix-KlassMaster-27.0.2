package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.QualifiedNameMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;

import java.io.IOException;
import java.util.List;

public class ASTComplexModuleSpecifier extends NameMatchingSpecifierNode {
    public boolean excludesModuleName;

    public ASTComplexModuleSpecifier() {
        super(182);
    }

    @Override
    public void execute(Object zkmScriptNode2, Object scriptEnvironment) throws ZKMException, IOException {
        ZKMScriptNode zkmScriptNode = (ZKMScriptNode) zkmScriptNode2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
        if (zkmScriptNode instanceof ASTRenameFilterParameter) {
            ((ASTRenameFilterParameter) zkmScriptNode).setModuleSpecifier(this);
        }
    }

    @Override
    public String getSpecText() {
        StringBuilder stringBuilder = new StringBuilder();
        String specText = ((QualifiedNameMatcher) this.jjtGetChild(0)).getSpecText();
        stringBuilder = stringBuilder.append(specText);
        specText = this.excludesModuleName ? "^" : "";

        return stringBuilder.append(specText).toString();
    }

    public void setExcludesModuleName() {
        this.excludesModuleName = true;
    }

    public double estimateMatchFraction() {
        double number = 1.0;
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        if (qualifiedNameMatcher instanceof ASTModuleName) {
            List list1 = ((ASTModuleName) qualifiedNameMatcher).getNameComponents();
            if (list1.size() > 0) {
                if (ASTRenameFilterParameter.isAnyWildcard((String) list1.get(list1.size() - 1))) {
                    if (list1.size() > 1) {
                        number *= 0.25;
                    }
                } else {
                    number *= 0.1;
                }
            }
        }

        return number;
    }

    @Override
    public boolean isLiteralName() {
        QualifiedNameMatcher qualifiedNameMatcher = (QualifiedNameMatcher) this.jjtGetChild(0);
        return qualifiedNameMatcher instanceof NameMatchingSpecifierNode ? ((NameMatchingSpecifierNode) qualifiedNameMatcher).isLiteralName() : false;
    }
}
