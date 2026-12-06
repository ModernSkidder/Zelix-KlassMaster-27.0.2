package com.zelix.klassmaster.classfile.hierarchy;

import com.zelix.klassmaster.classfile.*;

import java.util.Enumeration;
import java.util.List;

public interface ClassMemberLookup extends ClassHierarchyQuery {
    List getNewFieldNames();

    boolean containsField(FieldSignature fieldSignature, ProgramClass programClass1);

    Enumeration enumerateProgramClasses();

    FieldInfo findField(String text, String text2, String text3);

    MethodInfo[] findMatchingMethods(ProgramClass programClass1, FieldNameTypeSignature fieldNameTypeSignature);

    void registerField(ProgramClass programClass1, FieldInfo fieldInfo);

    void registerMethod(MethodInfo methodInfo1, ProgramClass programClass1);

    Enumeration enumerateFieldsNamed(String text);

    Enumeration enumerateMethodSignaturesNamed(String text);

    Enumeration enumerateClassesDeclaringMethod(MethodSignature methodSignature1);

    boolean declaresMethod(MethodSignature methodSignature1, ProgramClass programClass1);

    boolean hasFieldNamed(String text, String text2);

    List getNewMethodNames();

    FieldInfo[] findFieldsByName(String text, String text2);

    FieldInfo findDeclaredField(Object context, Object context2);

    FieldInfo[] findFieldsBySignature(Object context);

    MethodInfo findDeclaredMethod(Object context, Object context2);
}
