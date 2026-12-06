package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.classfile.*;
import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Set;

public abstract class AbstractExclusionSpec implements ClassHierarchyQuery {
    public final ClassRepository classRepository;
    public final List exclusionStatements;
    public final ScriptEnvironment scriptEnvironment;
    public final PrintWriter logWriter;

    public AbstractExclusionSpec(ClassRepository classRepository1, List list1, ScriptEnvironment scriptEnvironment1) {
        this.classRepository = classRepository1;
        this.exclusionStatements = list1;
        this.scriptEnvironment = scriptEnvironment1;
        this.logWriter = scriptEnvironment1.getLogWriter();
    }

    public static String formatMethodSignature(AbstractMethodInfo abstractMethodInfo, long value) throws IOException {
        return formatMethod(abstractMethodInfo, false, (ClassHierarchyQuery) null);
    }

    public static final String formatField(AbstractFieldInfo abstractFieldInfo, boolean flag,
            ClassHierarchyQuery classHierarchyQuery) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        if (flag) {
            stringBuilder.append(abstractFieldInfo.formatAnnotations(classHierarchyQuery));
        }

        stringBuilder.append(abstractFieldInfo.getModifierString());
        String originalDescriptor = abstractFieldInfo.getOriginalDescriptor();
        if (originalDescriptor.length() == 1) {
            stringBuilder.append(ConstantPoolEntry.getPrimitiveTypeName(originalDescriptor));
        } else {
            stringBuilder.append(ZKMUtils.descriptorToJavaName(originalDescriptor));
        }

        stringBuilder.append(" ");
        stringBuilder.append(abstractFieldInfo.getOriginalMemberName());
        if (abstractFieldInfo.isRenamed() || abstractFieldInfo.isDescriptorChanged()) {
            stringBuilder.append(" (");
            String typeName = abstractFieldInfo.getTypeName();
            stringBuilder.append(typeName);
            stringBuilder.append(" ");
            stringBuilder.append(abstractFieldInfo.getSourceName());
            stringBuilder.append(')');
        }

        return stringBuilder.toString();
    }

    public static String getClassMatchName(ClassFileBase classFileBase) {
        return HiddenOptionFlags.MATCH_ORIGINAL_NAMES ? classFileBase.getOriginalPackagePath() : classFileBase.getPackagePath();
    }

    public static String getMethodMatchName(AbstractMethodInfo abstractMethodInfo) {
        return HiddenOptionFlags.MATCH_ORIGINAL_NAMES ? abstractMethodInfo.getOriginalMemberName() : abstractMethodInfo.getJvmName();
    }

    public static final String formatClassWithModifiers(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        return formatClass(classFileBase, classHierarchyQuery, true);
    }

    public static String getClassSimpleMatchName(ClassFileBase classFileBase) {
        return HiddenOptionFlags.MATCH_ORIGINAL_NAMES ? classFileBase.getOriginalSimpleName() : classFileBase.getSimpleName();
    }

    public static String formatMethodWithModifiers(AbstractMethodInfo abstractMethodInfo,
            ClassHierarchyQuery classHierarchyQuery) throws IOException {
        return formatMethod(abstractMethodInfo, true, classHierarchyQuery);
    }

    public static String getFieldMatchName(AbstractFieldInfo abstractFieldInfo) {
        return HiddenOptionFlags.MATCH_ORIGINAL_NAMES ? abstractFieldInfo.getOriginalMemberName() : abstractFieldInfo.getSourceName();
    }

    public static String formatMethod(AbstractMethodInfo abstractMethodInfo, boolean flag,
            ClassHierarchyQuery classHierarchyQuery) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        if (flag) {
            stringBuilder.append(abstractMethodInfo.formatAnnotations(classHierarchyQuery));
        }

        stringBuilder.append(abstractMethodInfo.getModifierString());
        stringBuilder.append(abstractMethodInfo.toOriginalDisplayString());
        StringBuilder stringBuilder1;
        String text;
        if (!abstractMethodInfo.isRenamed()) {
            if (!abstractMethodInfo.isDescriptorChanged()) {
                return stringBuilder.toString();
            }

            stringBuilder1 = stringBuilder;
            text = " (";
        } else {
            stringBuilder1 = stringBuilder;
            text = " (";
        }

        stringBuilder1.append(text);
        stringBuilder.append(abstractMethodInfo.buildDeclaration(false).trim());
        stringBuilder.append(')');
        return stringBuilder.toString();
    }

    public static final String formatFieldWithModifiers(AbstractFieldInfo abstractFieldInfo,
            ClassHierarchyQuery classHierarchyQuery) throws IOException {
        return formatField(abstractFieldInfo, true, classHierarchyQuery);
    }

    public static String getMemberMatchDescriptor(MemberInfo memberInfo1) {
        return HiddenOptionFlags.MATCH_ORIGINAL_NAMES ? memberInfo1.getOriginalDescriptor() : memberInfo1.getDescriptor();
    }

    public static final String formatClass(ClassFileBase classFileBase, ClassHierarchyQuery classHierarchyQuery,
            boolean flag) throws ZKMException, IOException {
        StringBuilder stringBuilder = new StringBuilder();
        if (flag) {
            stringBuilder.append(classFileBase.formatInheritedAnnotations(classHierarchyQuery));
        }

        if (stringBuilder.length() > 0 && stringBuilder.charAt(stringBuilder.length() - 1) != ' ') {
            stringBuilder.append(' ');
        }

        stringBuilder.append(classFileBase.getModifierString());
        if (stringBuilder.length() > 0 && stringBuilder.charAt(stringBuilder.length() - 1) != ' ') {
            stringBuilder.append(' ');
        }

        stringBuilder.append(classFileBase.getOriginalDottedName());
        if (classFileBase.isRenamed()) {
            stringBuilder.append(" (");
            stringBuilder.append(classFileBase.getDottedClassName());
            stringBuilder.append(')');
        }

        return stringBuilder.toString();
    }

    @Override
    public ClassResolver getClassResolver() {
        return this.classRepository.getClassResolver();
    }

    public boolean canUseFieldNameIndex() {
        return !HiddenOptionFlags.MATCH_ORIGINAL_NAMES || !this.classRepository.isHierarchySealed();
    }

    @Override
    public final boolean isHierarchySealed() {
        return this.classRepository.isHierarchySealed();
    }

    @Override
    public final Set getClassAnnotations(Object context, String text, Integer integer,
            boolean flag) throws ZKMException, IOException {
        boolean flag2 = (Boolean) context;
        ClassRepository classRepository1 = this.classRepository;
        Boolean boolean1 = flag;
        Integer integer1 = integer;
        String text2 = text;
        return classRepository1.getClassAnnotations(flag2, text2, integer1, boolean1);
    }

    @Override
    public final boolean isSubclass(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.isSubclass(text, text2);
    }

    @Override
    public boolean isObjectMethodSignature(Object methodSignature) {
        MethodSignature methodSignature1 = (MethodSignature) methodSignature;
        return this.classRepository.isObjectMethodSignature(methodSignature1);
    }

    @Override
    public final boolean extendsAnnotatedClass(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.extendsAnnotatedClass(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final Set getClassAnnotations(String text, Integer integer, boolean flag) throws ZKMException, IOException {
        Boolean boolean1 = flag;
        Integer integer1 = integer;
        String text2 = text;
        return this.getClassAnnotations(true, text2, integer1, boolean1);
    }

    @Override
    public final boolean implementsInterface(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.implementsInterface(text, text2);
    }

    @Override
    public final boolean isHierarchyMarked() {
        return this.classRepository.isHierarchyMarked();
    }

    public boolean canUseMethodNameIndex() {
        return !HiddenOptionFlags.MATCH_ORIGINAL_NAMES || !this.classRepository.isHierarchyMarked();
    }

    @Override
    public final boolean implementsAnnotatedInterface(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.implementsAnnotatedInterface(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean implementsAnnotatedInterfaceByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.implementsAnnotatedInterfaceByOriginalName(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean implementsInterfaceByOriginalName(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.implementsInterfaceByOriginalName(text, text2);
    }

    public final String describeClass(ClassFileBase classFileBase) throws ZKMException, IOException {
        return formatClass(classFileBase, this.classRepository, true);
    }

    @Override
    public String getOriginalClassName(Object context) {
        String text = (String) context;
        return this.classRepository.getOriginalClassName(text);
    }

    @Override
    public final boolean extendsAnnotatedClassByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.extendsAnnotatedClassByOriginalName(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean hasOriginalNameCaches() {
        return this.classRepository.hasOriginalNameCaches();
    }

    @Override
    public final boolean isSubclassByOriginalName(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.isSubclassByOriginalName(text, text2);
    }
}
