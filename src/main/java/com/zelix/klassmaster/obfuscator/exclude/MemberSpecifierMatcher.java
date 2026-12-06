package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;

import java.io.IOException;

public interface MemberSpecifierMatcher extends DescribableSpec {
    boolean hasMatchingMember(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException;
}
