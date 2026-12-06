package com.zelix.klassmaster.obfuscator.flow;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AbstractExclusionSpec;
import com.zelix.klassmaster.obfuscator.exclude.ExclusionHandlerBase;
import com.zelix.klassmaster.obfuscator.exclude.RenameFilterParamComparator;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.ArrayEnumeration;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class FlowObfuscationExclusions extends ExclusionHandlerBase {
    public ChangeLogMapping changeLogMapping;

    public FlowObfuscationExclusions(ClassRepository classRepository1, List list1, List list2,
            ChangeLogMapping changeLogMapping1, ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(classRepository1, list1, list2, scriptEnvironment1);
        this.changeLogMapping = changeLogMapping1;
        if (classRepository1.hasProgramClasses()) {
            this.initializeCandidateMaps(classRepository1.enumerateProgramClasses(), classRepository1.getClassCount());
            this.processExclusionParameters();
        }
    }

    public final void unexcludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
        if (programClass1 != null) {
            this.includedMethods.put(methodInfo1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                ProgramClass programClass2 = methodInfo1.getOwnerProgramClass();
                super.logWriter
                        .println(
                                "\tUNEXCLUDING from flow obfuscation method \""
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

    public final void excludeMethod(MethodInfo methodInfo1, String text) throws ZKMException, IOException {
        ProgramClass programClass1 = (ProgramClass) this.includedMethods.remove(methodInfo1);
        if (programClass1 != null) {
            this.excludedMethods.put(methodInfo1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                ProgramClass programClass2 = methodInfo1.getOwnerProgramClass();
                String text2 = AbstractExclusionSpec.formatMethodWithModifiers(methodInfo1, this)
                        + "\" in class \""
                        + this.describeClass(programClass2)
                        + "\" because of \""
                        + text
                        + "\"";
                super.logWriter.println("\tExcluding from flow obfuscation method \"" + text2);
                if (HiddenOptionFlags.FLOW_EXCLUDES_EXCEPTION_OBFUSCATION) {
                    super.logWriter.println("\tExcluding from exception obfuscation method \"" + text2);
                }
            }
        }
    }

    public final void initializeCandidateMaps(Enumeration enumeration, int value) {
        super.includedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        super.excludedClasses = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value));
        this.includedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));
        this.excludedMethods = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(value * 5));

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            super.includedClasses.put(programClass1, programClass1);
            ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

            while (arrayEnumeration.hasMoreElements()) {
                MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
                this.includedMethods.put(methodInfo1, methodInfo1.getOwnerProgramClass());
            }
        }
    }

    public void excludeFromPredicateFields(ProgramClass programClass1, String text) throws ZKMException, IOException {
        if (super.includedClasses.containsKey(programClass1)) {
            if (this.changeLogMapping != null && this.changeLogMapping.hasFlowData(programClass1.getClassName())) {
                if (super.logWriter != null) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Could NOT exclude class \""
                                            + this.describeClass(programClass1)
                                            + "\" from getting flow obfuscation fields because change log \""
                                            + this.changeLogMapping.getChangeLogName()
                                            + "\" specifies that it does : \""
                                            + text
                                            + "\"."
                            );
                }

                return;
            }

            ProgramClass programClass2 = (ProgramClass) super.includedClasses.remove(programClass1);
            super.excludedClasses.put(programClass1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter
                        .println("\tExcluding from getting flow obfuscation fields class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }
        }
    }

    @Override
    public final void unexcludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        if (super.excludedClasses.remove(programClass1) != null) {
            super.includedClasses.put(programClass1, programClass1);
            if (super.scriptEnvironment.isVerbose()) {
                super.logWriter.println("\tUNEXCLUDING from flow obfuscation class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }
        }

        ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

        while (arrayEnumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
            ProgramClass programClass2 = (ProgramClass) this.excludedMethods.remove(methodInfo1);
            if (programClass2 != null) {
                this.includedMethods.put(methodInfo1, programClass2);
            }
        }
    }

    public final void processExclusionParameters() throws ZKMException, IOException {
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
            super.logWriter.println("\tObfuscate Flow Exclusion parameters:");
            Iterator iterator = vector.iterator();

            while (iterator.hasNext()) {
                ASTRenameFilterParameter renameFilterParameter2 = (ASTRenameFilterParameter) iterator.next();
                super.logWriter.println("\t\t\"" + renameFilterParameter2 + "\"");
            }
        }

        Iterator iterator1 = vector.iterator();

        while (iterator1.hasNext()) {
            ASTRenameFilterParameter renameFilterParameter3 = (ASTRenameFilterParameter) iterator1.next();
            if (renameFilterParameter3.isMethodSpecifier()
                    || renameFilterParameter3.isClassSpecifier()
                    || renameFilterParameter3.isFieldSpecifier() && renameFilterParameter3.isAnyFieldWithoutType()) {
                if (renameFilterParameter3.isClassSpecifier() && renameFilterParameter3.hasLinkClassName()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '" + renameFilterParameter3 + "' in 'obfuscateFlowExclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                    true
                            );
                } else if (renameFilterParameter3.isMethodSpecifier() && renameFilterParameter3.hasLinkMethodSignature()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '" + renameFilterParameter3 + "' in 'obfuscateFlowExclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                    true
                            );
                } else if (renameFilterParameter3.isMethodSpecifier() && renameFilterParameter3.hasClassCaretTag()) {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '" + renameFilterParameter3 + "' in 'obfuscateFlowExclude' statement cannot use the '^' syntax. It will be ignored.", true
                            );
                } else {
                    if (renameFilterParameter3.isMethodSpecifier() && renameFilterParameter3.hasPlusSignatureClasses()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '"
                                                + renameFilterParameter3
                                                + "' in 'obfuscateFlowExclude' cannot use the '"
                                                + "+signatureClasses"
                                                + "' keyword. It will be ignored.",
                                        true
                                );
                    } else if (renameFilterParameter3.isClassSpecifier() && renameFilterParameter3.isClassPlusSpec()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '" + renameFilterParameter3 + "' in 'obfuscateFlowExclude' cannot use the '" + "+" + "' tag. The tag will be ignored.",
                                        true
                                );
                    }

                    renameFilterParameter3.applyFlowExclusion(this);
                }
            } else {
                super.scriptEnvironment
                        .logWarning(
                                "Parameter '"
                                        + renameFilterParameter3
                                        + "' in 'obfuscateFlowExclude' statement is not a class or method exclusion parameter. It will be ignored.",
                                true
                        );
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
                            "An 'obfuscateFlowUnexclude' statement can only operate on the results of an 'obfuscateFlowExclude' statement. No 'obfuscateFlowExclude' statement is in effect so the 'obfuscateFlowUnexclude' statement will be ignored.",
                            true
                    );
        } else {
            Collections.sort(vector1, new RenameFilterParamComparator());
            if (super.scriptEnvironment.isVerbose() && vector1.size() > 0) {
                super.logWriter.println("\tObfuscate Flow Unexclusion parameters:");
                Iterator iterator2 = vector1.iterator();

                while (iterator2.hasNext()) {
                    ASTRenameFilterParameter renameFilterParameter4 = (ASTRenameFilterParameter) iterator2.next();
                    super.logWriter.println("\t\t\"" + renameFilterParameter4 + "\"");
                }
            }

            Iterator iterator3 = vector1.iterator();

            while (iterator3.hasNext()) {
                ASTRenameFilterParameter renameFilterParameter5 = (ASTRenameFilterParameter) iterator3.next();
                if (renameFilterParameter5.isMethodSpecifier()
                        || renameFilterParameter5.isClassSpecifier()
                        || renameFilterParameter5.isFieldSpecifier() && renameFilterParameter5.isAnyFieldWithoutType()) {
                    if (renameFilterParameter5.isClassSpecifier() && renameFilterParameter5.hasLinkClassName()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '"
                                                + renameFilterParameter5
                                                + "' in 'obfuscateFlowUnexclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                        true
                                );
                    } else if (renameFilterParameter5.isMethodSpecifier() && renameFilterParameter5.hasLinkMethodSignature()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '"
                                                + renameFilterParameter5
                                                + "' in 'obfuscateFlowUnexclude' statement cannot use the '<link>' syntax. It will be ignored.",
                                        true
                                );
                    } else if (renameFilterParameter5.isMethodSpecifier() && renameFilterParameter5.hasClassCaretTag()) {
                        super.scriptEnvironment
                                .logWarning(
                                        "Parameter '" + renameFilterParameter5 + "' in 'obfuscateFlowUnexclude' statement cannot use the '^' syntax. It will be ignored.",
                                        true
                                );
                    } else {
                        if (renameFilterParameter5.isMethodSpecifier() && renameFilterParameter5.hasPlusSignatureClasses()) {
                            super.scriptEnvironment
                                    .logWarning(
                                            "Parameter '"
                                                    + renameFilterParameter5
                                                    + "' in 'obfuscateFlowUnexclude' cannot use the '"
                                                    + "+signatureClasses"
                                                    + "' keyword. It will be ignored.",
                                            true
                                    );
                        } else if (renameFilterParameter5.isClassSpecifier() && renameFilterParameter5.isClassPlusSpec()) {
                            super.scriptEnvironment
                                    .logWarning(
                                            "Parameter '"
                                                    + renameFilterParameter5
                                                    + "' in 'obfuscateFlowUnexclude' cannot use the '"
                                                    + "+"
                                                    + "' tag. The tag will be ignored.",
                                            true
                                    );
                        }

                        renameFilterParameter5.applyFlowUnexclusion(this);
                    }
                } else {
                    super.scriptEnvironment
                            .logWarning(
                                    "Parameter '"
                                            + renameFilterParameter5
                                            + "' in 'obfuscateFlowUnexclude' statement is not a class or method exclusion parameter. It will be ignored.",
                                    true
                            );
                }
            }
        }
    }

    public void unexcludeFromPredicateFields(ProgramClass programClass1, String text) throws ZKMException, IOException {
        if (super.excludedClasses.containsKey(programClass1)) {
            ProgramClass programClass2 = (ProgramClass) super.excludedClasses.remove(programClass1);
            super.includedClasses.put(programClass1, programClass1);
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                super.logWriter
                        .println("\tUNEXCLUDING from getting flow obfuscation fields class \"" + this.describeClass(programClass1) + "\" because of \"" + text + "\"");
            }
        }
    }

    public final boolean excludeClassInternal(ProgramClass programClass1, String text,
            boolean flag) throws ZKMException, IOException {
        Object context = super.includedClasses.remove(programClass1);
        if (context != null) {
            super.excludedClasses.put(programClass1, programClass1);
            label34:
            if (super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                String text2 = this.describeClass(programClass1) + "\" because of \"" + text + "\"";
                super.logWriter.println("\tExcluding from flow obfuscation class \"" + text2);
                PrintWriter printWriter;
                if (!flag) {
                    if (!HiddenOptionFlags.FLOW_EXCLUDES_EXCEPTION_OBFUSCATION) {
                        break label34;
                    }

                    printWriter = super.logWriter;
                } else {
                    printWriter = super.logWriter;
                }

                printWriter.println("\tExcluding from exception obfuscation class \"" + text2);
            }
        }

        ArrayEnumeration arrayEnumeration = programClass1.enumerateMethods();

        while (arrayEnumeration.hasMoreElements()) {
            MethodInfo methodInfo1 = (MethodInfo) arrayEnumeration.nextElement();
            ProgramClass programClass2 = (ProgramClass) this.includedMethods.remove(methodInfo1);
            if (programClass2 != null) {
                this.excludedMethods.put(methodInfo1, programClass2);
            }
        }

        return context != null;
    }

    @Override
    public final boolean excludeClass(ProgramClass programClass1, String text) throws ZKMException, IOException {
        return this.excludeClassInternal(programClass1, text, false);
    }

    public boolean isExcludedFromPredicateFields(Object context) {
        return super.excludedClasses.containsKey(context);
    }
}
