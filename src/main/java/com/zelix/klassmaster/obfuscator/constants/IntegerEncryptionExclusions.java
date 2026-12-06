package com.zelix.klassmaster.obfuscator.constants;

import com.zelix.klassmaster.classfile.FieldInfo;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AbstractExclusionSpec;
import com.zelix.klassmaster.obfuscator.exclude.ExclusionHandlerBase;
import com.zelix.klassmaster.obfuscator.exclude.RenameFilterParamComparator;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.ArrayEnumeration;
import com.zelix.klassmaster.util.EmptyEnumeration;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class IntegerEncryptionExclusions extends ExclusionHandlerBase {
    public ListMultimap excludedFieldsByClass = new ListMultimap();
    public ListMultimap excludedMethodsByClass = new ListMultimap();

    public IntegerEncryptionExclusions(ClassRepository classRepository1, List list1, List list2,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(classRepository1, list1, list2, scriptEnvironment1);
        if (classRepository1.hasProgramClasses()) {
            this.initMemberMaps(classRepository1.enumerateProgramClasses(), classRepository1.getClassCount());
            this.applyExclusionParameters();
        }
    }

    public final void unexcludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = methodInfo1.getOwnerProgramClass();
        if (super.excludedClasses.containsKey(programClass1)) {
            super.scriptEnvironment
                    .logWarning(
                            "Cannot UNexclude Integer constants in method \""
                                    + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                    + "\" in class \""
                                    + this.describeClass(programClass1)
                                    + "\" because class is excluded from all Integer Constant Encryption."
                    );
        } else {
            ProgramClass programClass2 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
            if (programClass2 != null) {
                this.includedMethods.put(methodInfo1, programClass2);
                this.excludedMethodsByClass.removeValue(methodInfo1.getOwnerProgramClass(), methodInfo1);
                if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                    super.logWriter
                            .println(
                                    "\tUNEXCLUDING all Integer constants in method \""
                                            + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                            + "\" in class \""
                                            + this.describeClass(programClass1)
                                            + "\" from Integer Constant Encryption because of \""
                                            + text
                                            + "\""
                            );
                }
            }
        }
    }

    public boolean hasExcludedFields(Object context) {
        return this.excludedFieldsByClass.containsKey(context);
    }

    public final void unexcludeField(FieldInfo fieldInfo, String text) throws ZKMException, IOException {
        if (fieldInfo.isIntCompatibleType()) {
            ProgramClass programClass1 = fieldInfo.getProgramClass();
            if (super.excludedClasses.containsKey(programClass1)) {
                super.scriptEnvironment
                        .logWarning(
                                "Cannot UNexclude initialization value of field \""
                                        + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                        + "\" in class \""
                                        + this.describeClass(programClass1)
                                        + "\" because class is excluded from all Integer encryption."
                        );
            } else {
                ProgramClass programClass2 = (ProgramClass) super.excludedFields.remove(fieldInfo);
                if (programClass2 != null) {
                    super.includedFields.put(fieldInfo, programClass2);
                    this.excludedFieldsByClass.removeValue(fieldInfo.getProgramClass(), fieldInfo);
                    if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                        super.logWriter
                                .println(
                                        "\tUNEXCLUDING initialization value of field \""
                                                + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                                + "\" in class \""
                                                + this.describeClass(programClass1)
                                                + "\" from Integer Constant Encryption because of \""
                                                + text
                                                + "\""
                                );
                    }
                }
            }
        }
    }

    public boolean hasExcludedMethods(Object context) {
        return this.excludedMethodsByClass.containsKey(context);
    }

    public final void applyExclusionParameters() throws ZKMException, IOException {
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

        Collections.sort(vector, new RenameFilterParamComparator());
        if (super.scriptEnvironment.isVerbose() && vector.size() > 0) {
            super.logWriter.println("\tInteger Constant Encryption Exclusion parameters:");
            Iterator iterator = vector.iterator();

            while (iterator.hasNext()) {
                ASTRenameFilterParameter renameFilterParameter2 = (ASTRenameFilterParameter) iterator.next();
                super.logWriter.println("\t\t\"" + renameFilterParameter2 + "\"");
            }
        }

        Iterator iterator1 = vector.iterator();

        while (iterator1.hasNext()) {
            ASTRenameFilterParameter renameFilterParameter3 = (ASTRenameFilterParameter) iterator1.next();
            if (!renameFilterParameter3.isClassSpecifier() && !renameFilterParameter3.isFieldSpecifier() && !renameFilterParameter3.isMethodSpecifier()) {
                super.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'encryptIntegerConstantsExclude' statement is not a class, field or method exclusion parameter. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter3.isClassSpecifier() && renameFilterParameter3.hasLinkClassName()) {
                super.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'encryptIntegerConstantsExclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                true
                        );
            } else if (renameFilterParameter3.isFieldSpecifier() && renameFilterParameter3.hasClassCaretTag()) {
                super.scriptEnvironment
                        .logWarning(
                                "Parameter '" + renameFilterParameter3 + "' in 'encryptIntegerConstantsExclude' statement cannot use the '^' syntax. It will be ignored.",
                                true
                        );
            } else {
                if (renameFilterParameter3.isClassSpecifier() && renameFilterParameter3.isClassPlusSpec()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '"
                                            + renameFilterParameter3
                                            + "' in 'encryptIntegerConstantsExclude' cannot use the '"
                                            + "+"
                                            + "' tag. The tag will be ignored.",
                                    true
                            );
                }

                renameFilterParameter3.applyIntegerEncryptionExclusion(this);
            }
        }

        int bc;
        if (super.unexclusionStatements == null) {
            bc = 0;
        } else {
            bc = super.unexclusionStatements.size();
        }

        HashMap hashMap1 = ZKMUtils.createHashMap();
        Vector vector1 = new Vector();

        for (int i = 0; i < bc; i++) {
            ParameterListStatement parameterListStatement1 = (ParameterListStatement) super.unexclusionStatements.get(i);
            Enumeration enumeration1 = parameterListStatement1.getRenameFilterParameters();

            while (enumeration1.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter1 = (ASTRenameFilterParameter) enumeration1.nextElement();
                if (!hashMap1.containsKey(renameFilterParameter1)) {
                    hashMap1.put(renameFilterParameter1, renameFilterParameter1);
                    vector1.addElement(renameFilterParameter1);
                }
            }
        }

        if (vector1.size() > 0 && vector.size() == 0) {
            super.scriptEnvironment
                    .logWarning(
                            "A 'encryptIntegerConstantsUnexclude' statement can only operate on the results of a 'encryptIntegerConstantsExclude' statement. No 'encryptIntegerConstantsExclude' statement is in effect so the 'encryptIntegerConstantsUnexclude' statement will be ignored.",
                            true
                    );
        } else {
            Collections.sort(vector1, new RenameFilterParamComparator());
            if (super.scriptEnvironment.isVerbose() && vector1.size() > 0) {
                super.logWriter.println("\tInteger Constant Encryption Unexclusion parameters:");
                Iterator iterator2 = vector1.iterator();

                while (iterator2.hasNext()) {
                    ASTRenameFilterParameter renameFilterParameter4 = (ASTRenameFilterParameter) iterator2.next();
                    super.logWriter.println("\t\t\"" + renameFilterParameter4 + "\"");
                }
            }

            Iterator iterator3 = vector1.iterator();

            while (iterator3.hasNext()) {
                ASTRenameFilterParameter renameFilterParameter5 = (ASTRenameFilterParameter) iterator3.next();
                if (!renameFilterParameter5.isClassSpecifier()
                        && !renameFilterParameter5.isFieldSpecifier()
                        && !renameFilterParameter5.isMethodSpecifier()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '"
                                            + renameFilterParameter5
                                            + "' in 'encryptIntegerConstantsUnexclude' statement is not a class, field or method exclusion parameter. It will be ignored.",
                                    true
                            );
                } else if (renameFilterParameter5.isClassSpecifier() && renameFilterParameter5.hasLinkClassName()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '"
                                            + renameFilterParameter5
                                            + "' in 'encryptIntegerConstantsUnexclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                    true
                            );
                } else if (renameFilterParameter5.isFieldSpecifier() && renameFilterParameter5.hasClassCaretTag()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '"
                                            + renameFilterParameter5
                                            + "' in 'encryptIntegerConstantsUnexclude' statement cannot use the '^' syntax. It will be ignored.",
                                    true
                            );
                } else {
                    if (renameFilterParameter5.isClassSpecifier() && renameFilterParameter5.isClassPlusSpec()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '"
                                                + renameFilterParameter5
                                                + "' in 'encryptIntegerConstantsUnexclude' cannot use the '"
                                                + "+"
                                                + "' tag. The tag will be ignored.",
                                        true
                                );
                    }

                    renameFilterParameter5.applyIntegerEncryptionUnexclusion(this);
                }
            }
        }
    }

    public final void initMemberMaps(Enumeration enumeration, int value) {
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
                this.includedMethods.put(methodInfo1, methodInfo1.getOwnerProgramClass());
            }
        }
    }

    @Override
    public final boolean excludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        Object context = super.includedClasses.remove(programClass1);
        if (context != null) {
            super.excludedClasses.put(programClass1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter
                        .println("\tExcluding from Integer Constant Encryption class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }
        }

        ArrayEnumeration arrayEnumeration = programClass1.enumerateFields();

        while (arrayEnumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) arrayEnumeration.nextElement();
            if (fieldInfo.isIntCompatibleType()) {
                this.excludedFieldsByClass.addValue(programClass1, fieldInfo);
                Object context2 = super.includedFields.remove(fieldInfo);
                if (context2 != null) {
                    super.excludedFields.put(fieldInfo, programClass1);
                }
            }
        }

        ArrayEnumeration arrayEnumeration1 = programClass1.enumerateMethods();

        while (arrayEnumeration1.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration1.nextElement();
            this.excludedMethodsByClass.addValue(programClass1, methodInfo1);
            if (this.includedMethods.remove(methodInfo1) != null) {
                this.excludedMethods.put(methodInfo1, programClass1);
            }
        }

        return context != null;
    }

    public final void excludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) this.includedMethods.remove(methodInfo1);
        if (programClass1 != null) {
            this.excludedMethods.put(methodInfo1, programClass1);
            this.excludedMethodsByClass.addValue(programClass1, methodInfo1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                ProgramClass programClass2 = methodInfo1.getOwnerProgramClass();
                super.logWriter
                        .println(
                                "\tExcluding all Integer constants in method \""
                                        + AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                                        + "\" in class \""
                                        + this.describeClass(programClass2)
                                        + "\" from Integer Constant Encryption because of \""
                                        + text
                                        + "\""
                        );
            }
        }
    }

    public Enumeration getExcludedFields(Object context) {
        List list1 = this.excludedFieldsByClass.getValues(context);
        return list1 != null ? Collections.enumeration(list1) : new EmptyEnumeration();
    }

    @Override
    public final void unexcludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        Object context = super.excludedClasses.remove(programClass1);
        ListMultimap listMultimap;
        if (context != null) {
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter
                        .println("\tUNEXCLUDING from Integer Constant Encryption class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }

            super.includedClasses.put(programClass1, programClass1);
            listMultimap = this.excludedFieldsByClass;
        } else {
            listMultimap = this.excludedFieldsByClass;
        }

        List list1 = listMultimap.removeKey(programClass1);
        if (context == null && list1 != null && super.scriptEnvironment.isVerbose() && super.logWriter != null) {
            super.logWriter
                    .println(
                            "\tUNEXCLUDING from Integer Constant Encryption initialization values of all fields of class \""
                                    + this.describeClass(programClass1)
                                    + "\" because of \""
                                    + text
                                    + "\""
                    );
        }

        ArrayEnumeration arrayEnumeration = programClass1.enumerateFields();

        while (arrayEnumeration.hasMoreElements()) {
            FieldInfo fieldInfo = (FieldInfo) arrayEnumeration.nextElement();
            if (fieldInfo.isIntCompatibleType()) {
                Object context2 = super.excludedFields.remove(fieldInfo);
                if (context2 != null) {
                    super.includedFields.put(fieldInfo, programClass1);
                }
            }
        }

        List list2 = this.excludedMethodsByClass.removeKey(programClass1);
        if (context == null && list2 != null && super.scriptEnvironment.isVerbose() && super.logWriter != null) {
            super.logWriter
                    .println(
                            "\tUNEXCLUDING from Integer Constant Encryption all Integer constants referenced by methods of class \""
                                    + this.describeClass(programClass1)
                                    + "\" because of \""
                                    + text
                                    + "\""
                    );
        }

        ArrayEnumeration arrayEnumeration1 = programClass1.enumerateMethods();

        while (arrayEnumeration1.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration1.nextElement();
            if (this.excludedMethods.remove(methodInfo1) != null) {
                this.includedMethods.put(methodInfo1, programClass1);
            }
        }
    }

    public Enumeration getExcludedMethods(Object context) {
        List list1 = this.excludedMethodsByClass.getValues(context);
        return list1 != null ? Collections.enumeration(list1) : new EmptyEnumeration();
    }

    public final void excludeField(FieldInfo fieldInfo, String text) throws ZKMException, IOException {
        if (fieldInfo.isIntCompatibleType()) {
            ProgramClass programClass1 = (ProgramClass) super.includedFields.remove(fieldInfo);
            if (programClass1 != null) {
                super.excludedFields.put(fieldInfo, programClass1);
                this.excludedFieldsByClass.addValue(programClass1, fieldInfo);
                if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                    ProgramClass programClass2 = fieldInfo.getProgramClass();
                    super.logWriter
                            .println(
                                    "\tExcluding initialization value of field \""
                                            + AbstractExclusionSpec.formatFieldWithModifiers(fieldInfo, this)
                                            + "\" in class \""
                                            + this.describeClass(programClass2)
                                            + "\" from Integer Constant Encryption because of \""
                                            + text
                                            + "\""
                            );
                }
            }
        }
    }
}
