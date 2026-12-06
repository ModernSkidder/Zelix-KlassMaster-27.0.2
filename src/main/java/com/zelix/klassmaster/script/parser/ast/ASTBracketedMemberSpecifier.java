package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.MemberSpecifierMatcher;

import java.io.IOException;

public class ASTBracketedMemberSpecifier extends OrSpecifierNode implements MemberSpecifierMatcher {
    public ASTBracketedMemberSpecifier() {
        super(150);
    }

    @Override
    public boolean hasMatchingMember(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        boolean flag = false;
        int count = this.children.length;

        for (int i = 0; i < count; i++) {
            if (((MemberSpecifierMatcher) this.children[i]).hasMatchingMember(classFileBase, classHierarchyQuery)) {
                flag = true;
                break;
            }
        }

        return super.negated ^ flag;
    }
}
