package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.DescribableSpec;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTContainingClause extends ZKMScriptSimpleNode {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public ASTContainingClause() {
        super(147);
    }

    private static void staticInit() {}

    @Override
    public void execute(Object astRenameFilterParameter, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        if (this.jjtGetNumChildren() > 0) {
            this.jjtGetChild(0).execute(this, scriptEnvironment1);
        }

        ((ASTRenameFilterParameter) astRenameFilterParameter).setContainingClause(this);
    }

    public final boolean containsMatchingMember(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        return this.jjtGetNumChildren() > 0 ? ((ASTComplexMemberSpecifier) this.jjtGetChild(0)).hasMatchingMember(classFileBase, classHierarchyQuery) : true;
    }

    public String toScriptText() {
        java.lang.StringBuilder stringBuilder1 = null;
        StringBuilder stringBuilder = new StringBuilder();
        int flowPredicate = ZKMScriptSimpleNode.getFlowPredicate();
        int count = this.jjtGetNumChildren();
        int value = flowPredicate;
        int bc = 0;

        while (true) {
            if (bc < count) {
                DescribableSpec describableSpec = (DescribableSpec) this.jjtGetChild(bc);
                if (value == 0) {
                    stringBuilder1 = stringBuilder;
                    if (value != 0) {
                        break;
                    }

                    stringBuilder.append(describableSpec.getSpecText());
                    if (bc < count - 1) {
                        stringBuilder.append(" && ");
                    }

                    bc++;
                }

                if (value == 0) {
                    continue;
                }
            }

            stringBuilder1 = new StringBuilder().append("containing{").append(stringBuilder.toString()).append('}');
            break;
        }

        return stringBuilder1.toString();
    }
}
