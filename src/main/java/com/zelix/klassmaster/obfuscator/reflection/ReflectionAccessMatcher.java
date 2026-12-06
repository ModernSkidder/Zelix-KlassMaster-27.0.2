package com.zelix.klassmaster.obfuscator.reflection;

import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AbstractExclusionSpec;
import com.zelix.klassmaster.obfuscator.exclude.ExclusionHandlerBase;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.ArrayEnumeration;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class ReflectionAccessMatcher extends ExclusionHandlerBase {
    public ReflectionAccessMatcher(ClassRepository classRepository1, List list1, List list2,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(classRepository1, list1, list2, scriptEnvironment1);
        if (classRepository1.hasProgramClasses()) {
            if (list1 != null && list1.size() != 0) {
                this.initAsNotAccessed(classRepository1.enumerateProgramClasses(), classRepository1.getClassCount());
            } else {
                this.initAsAccessed(classRepository1.enumerateProgramClasses(), classRepository1.getClassCount());
            }

            this.applyAccessStatements();
        }
    }

    @Override
    public final void unexcludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        if (super.excludedClasses.remove(programClass1) != null) {
            super.includedClasses.put(programClass1, programClass1);
            if (super.scriptEnvironment.isVerbose()) {
                super.logWriter
                        .println("\tMatched as NOT accessed by Reflection class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }
        }
    }

    public void initMatchMaps(int value) {
        super.includedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.excludedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.includedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        super.excludedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.includedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.excludedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
    }

    public final void markFieldAccessed(FieldInfo fieldInfo, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) super.includedFields.remove(fieldInfo);
        if (programClass1 != null) {
            super.excludedFields.put(fieldInfo, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                ProgramClass programClass2 = fieldInfo.getProgramClass();
                super.logWriter
                        .println(
                                "\tMatched as accessed by Reflection field \""
                                        + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                        + "\" in class \""
                                        + this.describeClass(programClass2)
                                        + "\" because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    public final void initAsNotAccessed(Enumeration enumeration, int value) {
        this.initMatchMaps(value);

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            super.includedClasses.put(programClass1, programClass1);
            ArrayEnumeration arrayEnumeration = programClass1.enumerateFields();

            while (arrayEnumeration.hasMoreElements()) {
                FieldInfo fieldInfo = (FieldInfo) arrayEnumeration.nextElement();
                super.includedFields.put(fieldInfo, fieldInfo.getProgramClass());
            }

            ArrayEnumeration arrayEnumeration1 = programClass1.enumerateMethods();

            while (arrayEnumeration1.hasMoreElements()) {
                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration1.nextElement();
                this.includedMethods.put(methodInfo1, methodInfo1.getOwnerProgramClass());
            }
        }
    }

    public final void initAsAccessed(Enumeration enumeration, int value) {
        this.initMatchMaps(value);

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            super.excludedClasses.put(programClass1, programClass1);
            ArrayEnumeration arrayEnumeration = programClass1.enumerateFields();

            while (arrayEnumeration.hasMoreElements()) {
                FieldInfo fieldInfo = (FieldInfo) arrayEnumeration.nextElement();
                super.excludedFields.put(fieldInfo, fieldInfo.getProgramClass());
            }

            ArrayEnumeration arrayEnumeration1 = programClass1.enumerateMethods();

            while (arrayEnumeration1.hasMoreElements()) {
                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration1.nextElement();
                this.excludedMethods.put(methodInfo1, methodInfo1.getOwnerProgramClass());
            }
        }
    }

    public final void applyAccessStatements() throws ZKMException, IOException {
        int count;
        if (super.exclusionStatements == null) {
            count = 0;
        } else {
            count = super.exclusionStatements.size();
        }

        HashMap hashMap = ZKMUtils.createHashMap();
        Vector vector = new Vector();

        for (int i = 0; i < count; i++) {
            ParameterListStatement parameterListStatement = (ParameterListStatement) super.exclusionStatements.get(i);
            Enumeration enumeration = parameterListStatement.getRenameFilterParameters();

            while (enumeration.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) enumeration.nextElement();
                if (!hashMap.containsKey(renameFilterParameter)) {
                    hashMap.put(renameFilterParameter, renameFilterParameter);
                    vector.addElement(renameFilterParameter);
                }
            }
        }

        if (super.scriptEnvironment.isVerbose() && vector.size() > 0) {
            super.logWriter.println("\taccessedByReflection parameters:");

            for (int i = vector.size() - 1; i >= 0; i += -1) {
                super.logWriter.println("\t\t" + vector.elementAt(i));
            }
        }

        for (int i = vector.size() - 1; i >= 0; i += -1) {
            ASTRenameFilterParameter renameFilterParameter2 = (ASTRenameFilterParameter) vector.elementAt(i);
            if (!renameFilterParameter2.isClassSpecifier() && !renameFilterParameter2.isMethodSpecifier() && !renameFilterParameter2.isFieldSpecifier()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter2
                                        + "' in 'accessedByReflection' statement is not a class, field or method exclusion parameter. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter2.isClassSpecifier() && renameFilterParameter2.hasLinkClassName()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter2
                                        + "' in 'accessedByReflection' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter2.isMethodSpecifier() && renameFilterParameter2.hasLinkMethodSignature()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter2
                                        + "' in 'accessedByReflection' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter2.isMethodSpecifier() && renameFilterParameter2.hasPlusSignatureClasses()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter2
                                        + "' in 'accessedByReflection' cannot use the '"
                                        + "+signatureClasses"
                                        + "' keyword. It will be ignored.",
                                true
                        );
            } else {
                renameFilterParameter2.applyReflectionExclusion(this);
            }
        }

        int be;
        if (super.unexclusionStatements == null) {
            be = 0;
        } else {
            be = super.unexclusionStatements.size();
        }

        HashMap hashMap1 = ZKMUtils.createHashMap();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < be; i++) {
            ParameterListStatement parameterListStatement1 = (ParameterListStatement) super.unexclusionStatements.get(i);
            Enumeration enumeration1 = parameterListStatement1.getRenameFilterParameters();

            while (enumeration1.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter1 = (ASTRenameFilterParameter) enumeration1.nextElement();
                if (!hashMap1.containsKey(renameFilterParameter1)) {
                    hashMap1.put(renameFilterParameter1, renameFilterParameter1);
                    arrayList.add(renameFilterParameter1);
                }
            }
        }

        if (super.scriptEnvironment.isVerbose() && arrayList.size() > 0) {
            super.logWriter.println("\taccessedByReflectionExclude parameters:");

            for (int i = arrayList.size() - 1; i >= 0; i += -1) {
                super.logWriter.println("\t\t\"" + arrayList.get(i) + "\"");
            }
        }

        for (int i = arrayList.size() - 1; i >= 0; i += -1) {
            ASTRenameFilterParameter renameFilterParameter3 = (ASTRenameFilterParameter) arrayList.get(i);
            if (!renameFilterParameter3.isClassSpecifier() && !renameFilterParameter3.isMethodSpecifier() && !renameFilterParameter3.isFieldSpecifier()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'accessedByReflectionExclude' statement is not a class, field or method exclusion parameter. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter3.isClassSpecifier() && renameFilterParameter3.hasLinkClassName()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'accessedByReflectionExclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter3.isMethodSpecifier() && renameFilterParameter3.hasLinkMethodSignature()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'accessedByReflectionExclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter3.isMethodSpecifier() && renameFilterParameter3.hasPlusSignatureClasses()) {
                super.scriptEnvironment
                        .logWarning(
                                "Auto Reflection Handling : Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'accessedByReflectionExclude' cannot use the '"
                                        + "+signatureClasses"
                                        + "' keyword. It will be ignored.",
                                true
                        );
            } else {
                renameFilterParameter3.applyReflectionUnexclusion(this);
            }
        }
    }

    public final void markMethodNotAccessed(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
        if (programClass1 != null) {
            this.includedMethods.put(methodInfo1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                ProgramClass programClass2 = methodInfo1.getOwnerProgramClass();
                super.logWriter
                        .println(
                                "\tMatched as NOT accessed by Reflection method \""
                                        + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                        + "\" in class \""
                                        + this.describeClass(programClass2)
                                        + "\" because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    @Override
    public final boolean excludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        Object context = super.includedClasses.remove(programClass1);
        if (context != null) {
            super.excludedClasses.put(programClass1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter.println("\tMatched as accessed by Reflection class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }
        }

        return context != null;
    }

    public final void markMethodAccessed(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) this.includedMethods.remove(methodInfo1);
        if (programClass1 != null) {
            this.excludedMethods.put(methodInfo1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                ProgramClass programClass2 = methodInfo1.getOwnerProgramClass();
                super.logWriter
                        .println(
                                "\tMatched as accessed by Reflection method \""
                                        + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                        + "\" in class \""
                                        + this.describeClass(programClass2)
                                        + "\" because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    public final void markFieldNotAccessed(FieldInfo fieldInfo, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = fieldInfo.getProgramClass();
        ProgramClass programClass2 = (ProgramClass) super.excludedFields.remove(fieldInfo);
        if (programClass2 != null) {
            super.includedFields.put(fieldInfo, programClass2);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter
                        .println(
                                "\tMatched as NOT accessed by Reflection field \""
                                        + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                        + "\" in class \""
                                        + this.describeClass(programClass1)
                                        + "\" because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }
}
