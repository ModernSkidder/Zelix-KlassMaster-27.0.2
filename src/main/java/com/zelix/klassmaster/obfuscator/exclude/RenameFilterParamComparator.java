package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;

import java.util.Comparator;

public class RenameFilterParamComparator implements Comparator {
    @Override
    public int compare(Object astRenameFilterParameter, Object astRenameFilterParameter2) {
        return this.compareParameters((ASTRenameFilterParameter) astRenameFilterParameter, (ASTRenameFilterParameter) astRenameFilterParameter2);
    }

    public int compareParameters(ASTRenameFilterParameter renameFilterParameter,
            ASTRenameFilterParameter renameFilterParameter1) {
        if (renameFilterParameter.computeSpecifierKind() < renameFilterParameter1.computeSpecifierKind()) {
            return -1;
        }
        return renameFilterParameter.computeSpecifierKind() > renameFilterParameter1.computeSpecifierKind()
                ? 1
                : renameFilterParameter.compareSpecificity(renameFilterParameter1);
    }
}
