package com.zelix.klassmaster.obfuscator.exclude;

import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.constants.IntegerEncryptionExclusions;
import com.zelix.klassmaster.obfuscator.constants.LongEncryptionExclusionHandler;
import com.zelix.klassmaster.obfuscator.exceptions.ExceptionObfuscationExclusions;
import com.zelix.klassmaster.obfuscator.flow.FlowObfuscationExclusions;
import com.zelix.klassmaster.obfuscator.rename.RootPackageNode;
import com.zelix.klassmaster.obfuscator.string.StringEncryptionExclusionSpec;
import com.zelix.klassmaster.obfuscator.trim.TrimProcessor;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.ArrayEnumeration;
import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.Map.Entry;

public class FixedClassesExclusionSet extends FixedClassMatchHandler {
    public final HashMap brokenFixedClassReasons = ZKMUtils.createHashMap();
    public final TwoKeyMap packageDependents;
    public final TwoKeyMap classDependents;
    public final TwoKeyMap fieldDependents;
    public final TwoKeyMap methodDependents;

    public FixedClassesExclusionSet(ClassRepository classRepository1, List list1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(classRepository1, list1, scriptEnvironment1);
        int classCount = classRepository1.getClassCount();
        this.packageDependents = new TwoKeyMap();
        this.classDependents = new TwoKeyMap(classCount, 13);
        this.fieldDependents = new TwoKeyMap(classCount * 5, 13);
        this.methodDependents = new TwoKeyMap(classCount * 5, 13);
        if (HiddenOptionFlags.FIXED_TOTALLY_UNCHANGED) {
            scriptEnvironment1.logMessage("Fixed classes will be saved completely unchanged because 'ZKM_FIXED_TOTALLY_UNCHANGED' set.");
        }

        if (classRepository1.getClassCount() > 0) {
            this.initializeCandidateMaps(classRepository1.enumerateProgramClasses(), classRepository1.getClassCount());
            this.processExclusionParameters();
            this.collectFixedDependencies();
        }
    }

    public void collectFixedDependencies() throws ZKMProcessingException {
        Enumeration enumeration = this.getExcludedClasses();

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String superclassName = programClass1.getSuperclassName();
            if (superclassName != null) {
                ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(superclassName);
                if (programClass2 != null) {
                    this.registerClassDependency(programClass2, programClass1);
                    if (!this.isClassExcluded(programClass2)) {
                        this.markClassExcluded(programClass2, programClass1);
                    }
                }
            }

            String[] strings = programClass1.getInterfaceNames();

            for (int i = 0; i < strings.length; i++) {
                String text = strings[i];
                ProgramClass programClass3 = ClassHierarchyNode.findProgramClass(text);
                if (programClass3 != null) {
                    this.registerClassDependency(programClass3, programClass1);
                    if (!this.isClassExcluded(programClass3)) {
                        this.markClassExcluded(programClass3, programClass1);
                    }
                }
            }

            FieldInfo[] fieldInfos = programClass1.getFieldInfos();

            for (int i = 0; i < fieldInfos.length; i++) {
                this.excludeDependentField(fieldInfos[i], programClass1);
            }

            MethodInfo[] methodInfos = programClass1.getMethodInfos();

            for (int i = 0; i < methodInfos.length; i++) {
                this.excludeDependentMethod(methodInfos[i], programClass1);
            }

            HashSet hashSet2 = ZKMUtils.createHashSet();
            HashSet hashSet = ZKMUtils.createHashSet();
            HashSet hashSet1 = ZKMUtils.createHashSet();
            programClass1.collectReferencedClasses(hashSet2, hashSet, hashSet1);
            Iterator iterator = hashSet2.iterator();

            while (iterator.hasNext()) {
                ProgramClass programClass4 = (ProgramClass) iterator.next();
                if (programClass4.isProgramClass()) {
                    this.registerClassDependency(programClass4, programClass1);
                    if (!this.isClassExcluded(programClass4)) {
                        this.markClassExcluded(programClass4, programClass1);
                    }
                }
            }

            iterator = hashSet.iterator();

            while (iterator.hasNext()) {
                FieldInfo fieldInfo = (FieldInfo) iterator.next();
                if (!this.isFieldExcluded(fieldInfo)) {
                    this.excludeDependentField(fieldInfo, programClass1);
                }
            }

            iterator = hashSet1.iterator();

            while (iterator.hasNext()) {
                MethodInfo methodInfo1 = (MethodInfo) iterator.next();
                if (!this.isMethodExcluded(methodInfo1)) {
                    this.excludeDependentMethod(methodInfo1, programClass1);
                }
            }
        }
    }

    public final void initializeCandidateMaps(Enumeration enumeration, int value) {
        super.includedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.excludedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.includedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        super.excludedFields = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.includedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.excludedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));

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
                if (!methodInfo1.isConstructor() && !methodInfo1.isStaticInitializer()) {
                    this.includedMethods.put(methodInfo1, methodInfo1.getOwnerProgramClass());
                }
            }
        }
    }

    public final void processExclusionParameters() throws ZKMException, IOException {
        int count = super.exclusionStatements.size();
        HashMap hashMap = ZKMUtils.createHashMap();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < count; i++) {
            ParameterListStatement parameterListStatement = (ParameterListStatement) super.exclusionStatements.get(i);
            Enumeration enumeration = parameterListStatement.getRenameFilterParameters();

            while (enumeration.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) enumeration.nextElement();
                if (!hashMap.containsKey(renameFilterParameter)) {
                    hashMap.put(renameFilterParameter, renameFilterParameter);
                    arrayList.add(renameFilterParameter);
                }
            }
        }

        if (super.scriptEnvironment.isVerbose() && arrayList.size() > 0) {
            super.logWriter.println("\tFixed classes parameters:");

            for (int i = arrayList.size() - 1; i >= 0; i += -1) {
                super.logWriter.println("\t\t" + arrayList.get(i));
            }
        }

        for (int i = arrayList.size() - 1; i >= 0; i += -1) {
            ASTRenameFilterParameter renameFilterParameter1 = (ASTRenameFilterParameter) arrayList.get(i);
            if (!renameFilterParameter1.isClassSpecifier()) {
                super.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter1 + "' in 'fixedClasses' statement is not a class exclusion parameter. It will be ignored.", true
                        );
            } else if (renameFilterParameter1.hasLinkClassName()) {
                super.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter1 + "' in 'fixedClasses' statement cannot use the '<link>' syntax. It will be ignored.", true
                        );
            } else {
                if (renameFilterParameter1.isClassPlusSpec()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '" + renameFilterParameter1 + "' in 'fixedClasses' statement cannot use the '" + "+" + "' tag. The tag will be ignored.",
                                    true
                            );
                }

                renameFilterParameter1.applyFixedClassesExclusion(this);
            }
        }
    }

    public final void excludeDependentMethod(MethodInfo methodInfo1, ProgramClass programClass1) {
        if ((ProgramClass) this.includedMethods.remove(methodInfo1) != null) {
            this.excludedMethods.put(methodInfo1, programClass1);
            ArrayList arrayList = methodInfo1.getDescriptorProgramClasses();
            if (arrayList != null) {
                for (int i = 0; i < arrayList.size(); i++) {
                    ProgramClass programClass2 = (ProgramClass) arrayList.get(i);
                    if (!this.isClassExcluded(programClass2)) {
                        this.markClassExcluded(programClass2, programClass1);
                    }
                }
            }
        }

        this.methodDependents.putValue(methodInfo1, programClass1, programClass1);
    }

    public final void applyTrimExclusions(TrimProcessor trimProcessor1,
            PrintWriter printWriter) throws ZKMException, IOException {
        printWriter.println("\tApplying trim exclusions specified by fixedClasses statement");
        Enumeration enumeration = this.getMatchedClasses();

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            String text = "Fixed class '" + this.describeClass(programClass1) + "'";
            trimProcessor1.excludeClass(programClass1, text);
            HashSet hashSet = ZKMUtils.createHashSet();
            HashSet hashSet1 = ZKMUtils.createHashSet();
            HashSet hashSet2 = ZKMUtils.createHashSet();
            HashSet hashSet3 = ZKMUtils.createHashSet();
            programClass1.collectFixedClassReferences(hashSet, hashSet1, hashSet2, hashSet3);
            if (!hashSet.isEmpty()) {
                Iterator iterator = hashSet.iterator();

                while (iterator.hasNext()) {
                    ProgramClass programClass2 = (ProgramClass) iterator.next();
                    trimProcessor1.excludeClass(programClass2, text);
                }
            }

            if (!hashSet1.isEmpty()) {
                Iterator iterator1 = hashSet1.iterator();

                while (iterator1.hasNext()) {
                    ProgramClass programClass3 = (ProgramClass) iterator1.next();
                    trimProcessor1.excludeClass(programClass3, text);
                }
            }

            if (!hashSet2.isEmpty()) {
                Iterator iterator2 = hashSet2.iterator();

                while (iterator2.hasNext()) {
                    FieldInfo fieldInfo = (FieldInfo) iterator2.next();
                    trimProcessor1.matchField(fieldInfo, text);
                }
            }

            if (!hashSet3.isEmpty()) {
                Iterator iterator3 = hashSet3.iterator();

                while (iterator3.hasNext()) {
                    MethodInfo methodInfo2 = (MethodInfo) iterator3.next();
                    trimProcessor1.matchMethod(methodInfo2, text);
                }
            }

            ArrayEnumeration arrayEnumeration = programClass1.enumerateFields();

            while (arrayEnumeration.hasMoreElements()) {
                FieldInfo fieldInfo1 = (FieldInfo) arrayEnumeration.nextElement();
                trimProcessor1.matchField(fieldInfo1, text);
            }

            ArrayEnumeration arrayEnumeration1 = programClass1.enumerateMethods();

            while (arrayEnumeration1.hasMoreElements()) {
                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration1.nextElement();
                trimProcessor1.matchMethod(methodInfo1, text);
            }
        }
    }

    public void reportClassRenamed(ProgramClass programClass1, String text) {
        String dottedClassName = programClass1.getDottedClassName();
        if (this.isMatchedClass(programClass1) && !this.brokenFixedClassReasons.containsKey(programClass1)) {
            this.brokenFixedClassReasons.put(programClass1, "'" + dottedClassName + "' given a new name by the input change log '" + text + "'");
            super.scriptEnvironment
                    .logWarning("Class '" + dottedClassName + "' was specified as 'fixed' but it has been given a new name by the input change log '" + text + "'");
        }

        if (this.hasClassDependents(programClass1)) {
            Map map1 = this.classDependents.getInnerMap(programClass1);
            if (map1 != null) {
                Iterator iterator = map1.keySet().iterator();

                while (iterator.hasNext()) {
                    ProgramClass programClass2 = (ProgramClass) iterator.next();
                    if (!this.brokenFixedClassReasons.containsKey(programClass2)) {
                        this.brokenFixedClassReasons.put(programClass2, "Class '" + dottedClassName + "' given a new name by the input change log '" + text + "'");
                        super.scriptEnvironment
                                .logWarning(
                                        "Class '"
                                                + programClass2.getDottedClassName()
                                                + "' was specified as 'fixed' but it has had to be changed because class '"
                                                + programClass1.getDottedClassName()
                                                + "' given a new name by the input change log '"
                                                + text
                                                + "'"
                                );
                    }
                }
            }
        }
    }

    public boolean hasClassDependents(Object context) {
        Map map1 = this.classDependents.getInnerMap(context);
        return map1 != null && map1.size() > 0;
    }

    public void reportFieldRenamed(FieldInfo fieldInfo, String text) {
        Map map1 = this.fieldDependents.getInnerMap(fieldInfo);
        if (map1 != null) {
            Iterator iterator = map1.keySet().iterator();

            while (iterator.hasNext()) {
                ProgramClass programClass1 = (ProgramClass) iterator.next();
                if (!this.brokenFixedClassReasons.containsKey(programClass1)) {
                    this.brokenFixedClassReasons
                            .put(
                                    programClass1,
                                    "Field '"
                                            + fieldInfo.toDisplayString()
                                            + "' in class '"
                                            + fieldInfo.getDottedClassName()
                                            + "' given a new name by the input change log '"
                                            + text
                                            + "'"
                            );
                    super.scriptEnvironment
                            .logWarning(
                                    "Class '"
                                            + programClass1.getDottedClassName()
                                            + "' was specified as 'fixed' but it has had to be changed because field '"
                                            + fieldInfo.toDisplayString()
                                            + "' in class '"
                                            + fieldInfo.getDottedClassName()
                                            + "' given a new name by the input change log '"
                                            + text
                                            + "'"
                            );
                }
            }
        }
    }

    public void registerClassDependency(ProgramClass programClass1, ProgramClass programClass2) {
        String packagePath = programClass1.getPackagePath();
        TwoKeyMap twoKeyMap;
        if (packagePath.length() > 0) {
            this.packageDependents.putValue(packagePath, programClass2, programClass1);
            String[] strings = RootPackageNode.getParentPackagePaths(packagePath);

            for (int i = 0; i < strings.length; i++) {
                this.packageDependents.putValue(strings[i], programClass2, programClass1);
            }

            twoKeyMap = this.classDependents;
        } else {
            twoKeyMap = this.classDependents;
        }

        twoKeyMap.putValue(programClass1, programClass2, programClass2);
    }

    public void reportMethodChanged(MethodInfo methodInfo1, String text, boolean flag) {
        Map map1 = this.methodDependents.getInnerMap(methodInfo1);
        if (map1 != null) {
            Iterator iterator = map1.keySet().iterator();

            while (iterator.hasNext()) {
                ProgramClass programClass1 = (ProgramClass) iterator.next();
                if (!this.brokenFixedClassReasons.containsKey(programClass1)) {
                    String text2 = flag ? "given a new name" : "given changed parameters";
                    this.brokenFixedClassReasons
                            .put(
                                    programClass1,
                                    "Method '"
                                            + methodInfo1.toDisplayString()
                                            + "' in class '"
                                            + methodInfo1.getDottedClassName()
                                            + "' "
                                            + text2
                                            + " by the input change log '"
                                            + text
                                            + "'"
                            );
                    super.scriptEnvironment
                            .logWarning(
                                    "Class '"
                                            + programClass1.getDottedClassName()
                                            + "' was specified as 'fixed' but it has had to be changed because method '"
                                            + methodInfo1.toDisplayString()
                                            + "' in class '"
                                            + methodInfo1.getDottedClassName()
                                            + "' "
                                            + text2
                                            + " by the input change log '"
                                            + text
                                            + "'"
                            );
                }
            }
        }
    }

    public String getBrokenReason(Object context) {
        return (String) this.brokenFixedClassReasons.get(context);
    }

    public void applyExclusions(NameExclusionSet nameExclusionSet, FlowObfuscationExclusions flowObfuscationExclusions,
            ExceptionObfuscationExclusions exceptionObfuscationExclusions,
            StringEncryptionExclusionSpec stringEncryptionExclusionSpec,
            IntegerEncryptionExclusions integerEncryptionExclusions,
            LongEncryptionExclusionHandler longEncryptionExclusionHandler,
            PrintWriter printWriter) throws ZKMException, IOException {
        printWriter.println("\tApplying exclusions specified by fixedClasses statement");
        Enumeration enumeration = this.getExcludedClasses();

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            ProgramClass programClass2 = (ProgramClass) super.excludedClasses.get(programClass1);
            String text = "Fixed class '" + this.describeClass(programClass2) + "'";
            String packagePath = programClass1.getPackagePath();
            if (packagePath != null && packagePath.length() > 0) {
                nameExclusionSet.excludePackage(packagePath, text);
            }

            nameExclusionSet.excludeClass(programClass1, text);
        }

        Enumeration enumeration1 = this.getExcludedFields();

        while (enumeration1.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) enumeration1.nextElement();
            ProgramClass programClass3 = (ProgramClass) super.excludedFields.get(fieldInfo);
            String text2 = "Fixed class '" + this.describeClass(programClass3) + "'";
            nameExclusionSet.excludeField(fieldInfo, text2);
        }

        Enumeration enumeration2 = this.getExcludedMethods();

        while (enumeration2.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) enumeration2.nextElement();
            ProgramClass programClass4 = (ProgramClass) this.excludedMethods.get(methodInfo1);
            String text3 = "Fixed class '" + this.describeClass(programClass4) + "'";
            nameExclusionSet.excludeMethod(methodInfo1, text3);
        }

        Enumeration enumeration3 = this.getMatchedClasses();

        while (enumeration3.hasMoreElements()) {
            ProgramClass programClass5 = (ProgramClass) enumeration3.nextElement();
            String text4 = "Fixed class '" + this.describeClass(programClass5) + "'";
            if (flowObfuscationExclusions != null) {
                flowObfuscationExclusions.excludeClassInternal(programClass5, text4, true);
            }

            if (exceptionObfuscationExclusions != null) {
                exceptionObfuscationExclusions.excludeClassInternal(programClass5, text4, true);
            }

            if (stringEncryptionExclusionSpec != null) {
                stringEncryptionExclusionSpec.excludeClass(programClass5, text4);
            }

            if (integerEncryptionExclusions != null) {
                integerEncryptionExclusions.excludeClass(programClass5, text4);
            }

            if (longEncryptionExclusionHandler != null) {
                longEncryptionExclusionHandler.excludeClass(programClass5, text4);
            }
        }
    }

    public boolean isFixedClassBroken(Object context) {
        return this.brokenFixedClassReasons.containsKey(context);
    }

    public final void excludeDependentField(FieldInfo fieldInfo, ProgramClass programClass1) {
        if ((ProgramClass) super.includedFields.remove(fieldInfo) != null) {
            super.excludedFields.put(fieldInfo, programClass1);
            ProgramClass programClass2 = fieldInfo.getTypeProgramClass();
            if (programClass2 != null && !this.isClassExcluded(programClass2)) {
                this.markClassExcluded(programClass2, programClass1);
            }
        }

        this.fieldDependents.putValue(fieldInfo, programClass1, programClass1);
    }

    public void reportPackageRenamed(String text, String text2) {
        if (this.hasPackageDependents(text)) {
            Map map1 = this.packageDependents.getInnerMap(text);
            if (map1 != null) {
                Iterator iterator = map1.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry entry = (Entry) iterator.next();
                    ProgramClass programClass1 = (ProgramClass) entry.getKey();
                    ProgramClass programClass2 = (ProgramClass) entry.getValue();
                    if (!this.brokenFixedClassReasons.containsKey(programClass1)) {
                        this.brokenFixedClassReasons
                                .put(
                                        programClass1,
                                        "Class '"
                                                + programClass2.getDottedClassName()
                                                + "' has been given a new fully qualified name by the input change log '"
                                                + text2
                                                + "'"
                                );
                        super.scriptEnvironment
                                .logWarning(
                                        "Class '"
                                                + programClass1.getDottedClassName()
                                                + "' was specified as 'fixed' but it has had to be changed because class '"
                                                + programClass2.getDottedClassName()
                                                + "' has been given a new fully qualified name by the input change log '"
                                                + text2
                                                + "'"
                                );
                    }
                }
            }
        }
    }

    public boolean hasPackageDependents(Object context) {
        Map map1 = this.packageDependents.getInnerMap(context);
        return map1 != null && map1.size() > 0;
    }
}
