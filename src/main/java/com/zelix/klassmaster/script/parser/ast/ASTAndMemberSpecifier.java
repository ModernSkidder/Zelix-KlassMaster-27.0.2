package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.DescribableSpec;
import com.zelix.klassmaster.obfuscator.exclude.MemberSpecifierMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTAndMemberSpecifier extends ZKMScriptSimpleNode implements MemberSpecifierMatcher {
    private static final String AND_SEPARATOR = " && ";
    public boolean negated = false;

    public ASTAndMemberSpecifier() {
        super(151);
    }

    @Override
    public boolean hasMatchingMember(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        int count = this.children.length;

        for (int i = 0; i < count; i++) {
            if (!((MemberSpecifierMatcher) this.children[i]).hasMatchingMember(classFileBase, classHierarchyQuery)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String getSpecText() {
        java.lang.StringBuffer stringBuffer2 = null;
        java.lang.StringBuffer stringBuffer1 = null;
        int value;
        StringBuffer stringBuffer;
        int count;
        int bd;
        label70:
        {
            label69:
            {
                label73:
                {
                    bd = ZKMScriptSimpleNode.getFlowPredicate();
                    stringBuffer = new StringBuffer();
                    value = bd;
                    count = this.children.length;
                    bd = (this.negated ? 1 : 0);
                    if (value == 0) {
                        if (this.negated) {
                            stringBuffer1 = stringBuffer;
                            break label73;
                        }

                        bd = count;
                    }

                    if (value != 0) {
                        break label70;
                    }

                    if (bd <= 1) {
                        break label69;
                    }

                    stringBuffer1 = stringBuffer;
                }

                stringBuffer1.append('(');
            }

            bd = 0;
        }

        int bc = bd;

        while (true) {
            if (bc < count) {
                DescribableSpec describableSpec = (DescribableSpec) this.children[bc];
                if (value == 0) {
                    if (value != 0) {
                        stringBuffer2 = stringBuffer;
                        break;
                    }

                    stringBuffer.append(describableSpec.getSpecText());
                    if (bc < count - 1) {
                        stringBuffer.append(AND_SEPARATOR);
                    }

                    bc++;
                }

                if (value == 0) {
                    continue;
                }
            }

            bd = (this.negated ? 1 : 0);
            if (value == 0) {
                if (this.negated) {
                    stringBuffer2 = stringBuffer;
                    break;
                }

                bd = count;
            }

            if (bd <= 1) {
                return (this.negated ? "!" : "") + stringBuffer.toString();
            }

            stringBuffer2 = stringBuffer;
            break;
        }

        stringBuffer2.append(')');
        return (this.negated ? "!" : "") + stringBuffer.toString();
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, scriptEnvironment1);
        }
    }
}
