package com.zelix.klassmaster.config;

import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.hierarchy.ClassResolver;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.TwoKeySetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class IgnoreMissingReferencesSpec implements ClassHierarchyQuery {
    public final Set ignoredClassNames = ZKMUtils.createHashSet();
    public final TwoKeySetMultiMap ignoredMemberRefs = new TwoKeySetMultiMap();
    public final ClassRepository classRepository;
    public final ScriptEnvironment scriptEnvironment;
    public final List filterParameters;

    public IgnoreMissingReferencesSpec(ClassRepository classRepository1, List list1,
            ScriptEnvironment scriptEnvironment1) {
        this.classRepository = classRepository1;
        this.scriptEnvironment = scriptEnvironment1;
        this.filterParameters = this.collectFilterParameters(list1);
        this.validateFilterParameters();
    }

    @Override
    public final boolean isHierarchySealed() {
        return this.classRepository.isHierarchySealed();
    }

    @Override
    public String getOriginalClassName(Object context) {
        String text = (String) context;
        return this.classRepository.getOriginalClassName(text);
    }

    @Override
    public Set getClassAnnotations(Object context, String text, Integer integer,
            boolean flag) throws ZKMException, IOException {
        return this.classRepository.getClassAnnotations(text, integer, flag);
    }

    public boolean isMissingFieldIgnored(ClassFileBase classFileBase, String text, String text2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.clearValue();
        if (this.filterParameters.isEmpty()) {
            observableHolder.setValue("No explicit specifications so ALL ignored by default");
            this.ignoredMemberRefs.addValue(classFileBase.getClassName(), text, text2);
            return true;
        }

        Iterator iterator = this.filterParameters.iterator();

        while (iterator.hasNext()) {
            ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) iterator.next();
            if (renameFilterParameter.isFieldSpecifier() && renameFilterParameter.matchesFieldSpec(this, classFileBase, text, text2)) {
                observableHolder.setValue(renameFilterParameter.toScriptText());
                this.ignoredMemberRefs.addValue(classFileBase.getClassName(), text, text2);
                return true;
            }

            if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.isClassPlusSpec()) {
                observableHolder.setValue(renameFilterParameter.toScriptText());
                this.ignoredMemberRefs.addValue(classFileBase.getClassName(), text, text2);
                return true;
            }
        }

        return false;
    }

    @Override
    public final boolean implementsAnnotatedInterface(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.implementsAnnotatedInterface(text, text2, complexAnnotationSpecifier);
    }

    public boolean isClassIgnored(Object context) {
        return this.ignoredClassNames.contains(context);
    }

    @Override
    public final boolean extendsAnnotatedClassByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.extendsAnnotatedClassByOriginalName(text, text2, complexAnnotationSpecifier);
    }

    public ScriptEnvironment getScriptEnvironment() {
        return this.scriptEnvironment;
    }

    @Override
    public final boolean implementsInterface(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.implementsInterface(text, text2);
    }

    @Override
    public final boolean isObjectMethodSignature(Object methodSignature) {
        MethodSignature methodSignature1 = (MethodSignature) methodSignature;
        return this.classRepository.isObjectMethodSignature(methodSignature1);
    }

    @Override
    public final boolean isSubclassByOriginalName(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.isSubclassByOriginalName(text, text2);
    }

    @Override
    public final boolean hasOriginalNameCaches() {
        return this.classRepository.hasOriginalNameCaches();
    }

    @Override
    public Set getClassAnnotations(String text, Integer integer, boolean flag) throws ZKMException, IOException {
        Boolean boolean1 = flag;
        Integer integer1 = integer;
        String text2 = text;
        return this.getClassAnnotations(true, text2, integer1, boolean1);
    }

    @Override
    public final boolean implementsAnnotatedInterfaceByOriginalName(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.implementsAnnotatedInterfaceByOriginalName(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean isHierarchyMarked() {
        return this.classRepository.isHierarchyMarked();
    }

    @Override
    public final boolean extendsAnnotatedClass(String text, String text2,
            ASTComplexAnnotationSpecifier complexAnnotationSpecifier) throws ZKMException, IOException {
        return this.classRepository.extendsAnnotatedClass(text, text2, complexAnnotationSpecifier);
    }

    @Override
    public final boolean isSubclass(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.isSubclass(text, text2);
    }

    public boolean isMissingMethodIgnored(ClassFileBase classFileBase, String text, String text2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.clearValue();
        if (this.filterParameters.isEmpty()) {
            observableHolder.setValue("No explicit specifications so ALL ignored by default");
            this.ignoredMemberRefs.addValue(classFileBase.getClassName(), text, text2);
            return true;
        }

        Iterator iterator = this.filterParameters.iterator();

        while (iterator.hasNext()) {
            ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) iterator.next();
            if (renameFilterParameter.isMethodSpecifier() && renameFilterParameter.matchesMethodSpec(this, classFileBase, text, text2)) {
                observableHolder.setValue(renameFilterParameter.toScriptText());
                this.ignoredMemberRefs.addValue(classFileBase.getClassName(), text, text2);
                return true;
            }

            if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.isClassPlusSpec()) {
                observableHolder.setValue(renameFilterParameter.toScriptText());
                this.ignoredMemberRefs.addValue(classFileBase.getClassName(), text, text2);
                return true;
            }
        }

        return false;
    }

    @Override
    public ClassResolver getClassResolver() {
        return this.classRepository.getClassResolver();
    }

    public List collectFilterParameters(List list1) {
        HashSet hashSet = ZKMUtils.createHashSet();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < list1.size(); i++) {
            Enumeration enumeration = ((ParameterListStatement) list1.get(i)).getRenameFilterParameters();

            while (enumeration.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) enumeration.nextElement();
                if (hashSet.add(renameFilterParameter)) {
                    arrayList.add(renameFilterParameter);
                }
            }
        }

        return arrayList;
    }

    @Override
    public final boolean implementsInterfaceByOriginalName(String text, String text2) throws ZKMException, IOException {
        return this.classRepository.implementsInterfaceByOriginalName(text, text2);
    }

    public void validateFilterParameters() {
        Iterator iterator = this.filterParameters.iterator();

        while (iterator.hasNext()) {
            ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) iterator.next();
            if (renameFilterParameter.isPackageSpecifier()) {
                this.scriptEnvironment
                        .logMessage(
                                "Parameter '" + renameFilterParameter + "' in 'ignoreMissingReferences' statement is a 'package' level parameter. It will be ignored.",
                                true
                        );
                iterator.remove();
            } else if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.hasLinkClassName()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter + "' in 'ignoreMissingReferences' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
                iterator.remove();
            } else if (renameFilterParameter.isMethodSpecifier() && renameFilterParameter.hasLinkMethodSignature()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter + "' in 'ignoreMissingReferences' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
                iterator.remove();
            } else if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.hasContainingClause()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter
                                        + "' in 'ignoreMissingReferences' statement cannot use the 'containing{...}' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.hasExtendsClause()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter + "' in 'ignoreMissingReferences' statement cannot use the 'extends' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.isStandaloneAnnotation()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter
                                        + "' in 'ignoreMissingReferences' statement cannot use the standalone annotation syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.hasImplementsClause()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter + "' in 'ignoreMissingReferences' statement cannot use the 'implements' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter.isMethodSpecifier() && renameFilterParameter.hasPlusSignatureClasses()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter
                                        + "' in 'ignoreMissingReferences' cannot use the '"
                                        + "+signatureClasses"
                                        + "' keyword. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter.isFieldSpecifier() && renameFilterParameter.hasClassCaretTag()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter
                                        + "' in 'ignoreMissingReferences' specification of containing class will ignored. However, field specification will be effective.",
                                true
                        );
            } else if (renameFilterParameter.isMethodSpecifier() && renameFilterParameter.hasClassCaretTag()) {
                this.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter
                                        + "' in 'ignoreMissingReferences' specification of containing class will ignored. However, method specification will be effective.",
                                true
                        );
            }
        }
    }

    public boolean isMissingClassIgnored(String text,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        observableHolder.clearValue();
        if (this.filterParameters.isEmpty()) {
            observableHolder.setValue("No explicit specifications so ALL ignored by default");
            this.ignoredClassNames.add(text);
            return true;
        }

        Iterator iterator = this.filterParameters.iterator();

        while (iterator.hasNext()) {
            ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) iterator.next();
            if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.matchesQualifiedClassName(text)) {
                observableHolder.setValue(renameFilterParameter.toScriptText());
                this.ignoredClassNames.add(text);
                return true;
            }

            if ((renameFilterParameter.isFieldSpecifier() || renameFilterParameter.isMethodSpecifier())
                    && renameFilterParameter.matchesCaretClassName(text)) {
                observableHolder.setValue(renameFilterParameter.toScriptText());
                this.ignoredClassNames.add(text);
                return true;
            }
        }

        return false;
    }
}
