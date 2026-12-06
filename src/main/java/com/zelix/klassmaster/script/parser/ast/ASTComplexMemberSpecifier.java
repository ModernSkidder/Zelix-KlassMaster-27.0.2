package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.MemberSpecifierMatcher;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;

import java.io.IOException;

public class ASTComplexMemberSpecifier extends ZKMScriptSimpleNode implements MemberSpecifierMatcher {
    public ASTComplexMemberSpecifier() {
        super(149);
    }

    @Override
    public final boolean hasMatchingMember(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        return ((MemberSpecifierMatcher) this.jjtGetChild(0)).hasMatchingMember(classFileBase, classHierarchyQuery);
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        this.jjtGetChild(0).execute(this, scriptEnvironment1);
    }

    @Override
    public String getSpecText() {
        new StringBuffer();
        return ((MemberSpecifierMatcher) this.jjtGetChild(0)).getSpecText();
    }
}
