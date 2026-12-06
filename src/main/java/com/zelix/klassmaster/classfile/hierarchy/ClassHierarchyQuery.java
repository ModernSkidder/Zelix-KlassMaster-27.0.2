package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier;

import java.io.IOException;
import java.util.Set;

public interface ClassHierarchyQuery {
    ClassResolver getClassResolver();

    boolean implementsInterfaceByOriginalName(String text, String text2) throws ZKMException, IOException;

    boolean isHierarchySealed();

    String getOriginalClassName(Object context);

    boolean hasOriginalNameCaches();

    boolean isSubclassByOriginalName(String text, String text2) throws ZKMException, IOException;

    Set getClassAnnotations(String text, Integer integer, boolean flag) throws ZKMException, IOException;

    boolean extendsAnnotatedClass(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException;

    Set getClassAnnotations(Object context, String text, Integer integer, boolean flag) throws ZKMException, IOException;

    boolean isSubclass(String text, String text2) throws ZKMException, IOException;

    boolean isObjectMethodSignature(Object context);

    boolean implementsAnnotatedInterface(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException;

    boolean implementsAnnotatedInterfaceByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException;

    boolean implementsInterface(String text, String text2) throws ZKMException, IOException;

    boolean extendsAnnotatedClassByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException;

    boolean isHierarchyMarked();
}
