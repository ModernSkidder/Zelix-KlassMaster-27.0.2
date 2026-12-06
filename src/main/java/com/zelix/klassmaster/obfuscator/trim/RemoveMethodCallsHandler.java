package com.zelix.klassmaster.obfuscator.trim;

import com.zelix.klassmaster.classfile.AbstractMethodInfo;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.insn.MethodBytecode;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.AbstractExclusionSpec;
import com.zelix.klassmaster.obfuscator.exclude.ContainedInSpecList;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.script.parser.ast.ParameterListStatement;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.*;

public class RemoveMethodCallsHandler extends ContainedInSpecList {
    public ListMultimap callersByMethod;
    public SetMultiMap removalCallers;

    public RemoveMethodCallsHandler(ClassRepository classRepository1, ListMultimap listMultimap, List list1, List list2,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        super(classRepository1, list1, list2, scriptEnvironment1);
        this.callersByMethod = listMultimap;
        if (classRepository1.hasProgramClasses()) {
            label35:
            {
                Set set1 = this.callersByMethod.keySet();
                int primeCapacity = ZKMUtils.getPrimeCapacity(set1.size());
                super.unmatchedMethods = ZKMUtils.createHashSet(primeCapacity);
                super.matchedMethods = ZKMUtils.createHashSet(primeCapacity);
                this.removalCallers = new SetMultiMap(primeCapacity);
                HashSet hashSet;
                if (list1 != null && list1.size() != 0) {
                    hashSet = super.unmatchedMethods;
                } else if (list2 != null) {
                    if (list2.size() > 0) {
                        super.matchedMethods.addAll(set1);
                        Iterator iterator = set1.iterator();

                        while (true) {
                            if (!iterator.hasNext()) {
                                break label35;
                            }

                            AbstractMethodInfo abstractMethodInfo = (AbstractMethodInfo) iterator.next();
                            this.removalCallers.addValue(abstractMethodInfo, (MethodBytecode) null);
                        }
                    }

                    hashSet = super.unmatchedMethods;
                } else {
                    hashSet = super.unmatchedMethods;
                }

                hashSet.addAll(set1);
            }

            this.applyStatements();
        }

        this.callersByMethod = null;
    }

    public void warnHigherLevelSpec(ASTRenameFilterParameter renameFilterParameter, String text) {
        if (renameFilterParameter.isContainedInMethodSpec() && renameFilterParameter.containedInHasCaretTag()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' has a '"
                                    + "containedIn"
                                    + "' clause which matches higher levels. The higher level specification will be ignored.",
                            true
                    );
        }

        if (renameFilterParameter.isContainedInMethodSpec() && renameFilterParameter.hasCaretTag()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' cannot match higher levels (e.g. containing class or package). The higher level specification will be ignored.",
                            true
                    );
        }
    }

    public final void excludeMethodCall(AbstractMethodInfo abstractMethodInfo, MethodBytecode methodBytecode1,
            String text) throws ZKMException, IOException {
        if (this.removalCallers.containsKey(abstractMethodInfo)) {
            if (methodBytecode1 == null) {
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("\tMatched for remove method calls exclusion method \"");
                stringBuilder.append(AbstractExclusionSpec.formatMethodWithModifiers(abstractMethodInfo, this));
                stringBuilder.append("\" in class \"");
                stringBuilder.append(this.describeClass(abstractMethodInfo.getOwningClass()));
                stringBuilder.append("\" referenced from any methods because of \"");
                stringBuilder.append(text);
                stringBuilder.append("\"");
                super.logWriter.println(stringBuilder.toString());
                this.unmarkForRemoval(abstractMethodInfo);
                this.removalCallers.removeKey(abstractMethodInfo);
            } else {
                SetMultiMap setMultiMap;
                if (this.removalCallers.containsValue(abstractMethodInfo, null)) {
                    this.removalCallers.removeValue(abstractMethodInfo, null);
                    this.removalCallers.addValues(abstractMethodInfo, this.callersByMethod.getValues(abstractMethodInfo));
                    setMultiMap = this.removalCallers;
                } else {
                    setMultiMap = this.removalCallers;
                }

                boolean flag = setMultiMap.removeValue(abstractMethodInfo, methodBytecode1);
                if (!this.removalCallers.containsKey(abstractMethodInfo)) {
                    this.unmarkForRemoval(abstractMethodInfo);
                }

                if (flag && super.scriptEnvironment.isVerbose() && super.logWriter != null) {
                    StringBuilder stringBuilder1 = new StringBuilder();
                    stringBuilder1.append("\tMatched for remove method calls exclusion method \"");
                    stringBuilder1.append(AbstractExclusionSpec.formatMethodWithModifiers(abstractMethodInfo, this));
                    stringBuilder1.append("\" in class \"");
                    stringBuilder1.append(this.describeClass(abstractMethodInfo.getOwningClass()));
                    stringBuilder1.append("\" contained in \"");
                    stringBuilder1.append(AbstractExclusionSpec.formatMethodWithModifiers(methodBytecode1.getMethod(), this));
                    stringBuilder1.append("\" in class \"");
                    stringBuilder1.append(this.describeClass(methodBytecode1.getOwningClass()));
                    stringBuilder1.append("\"");
                    stringBuilder1.append(" because of \"");
                    stringBuilder1.append(text);
                    stringBuilder1.append("\"");
                    super.logWriter.println(stringBuilder1.toString());
                }
            }
        }
    }

    @Override
    public Enumeration getMemberOwnerClasses() {
        return null;
    }

    public Set getCallers(AbstractMethodInfo abstractMethodInfo) {
        return ZKMUtils.createHashSetFrom(this.callersByMethod.getValues(abstractMethodInfo));
    }

    public final void applyStatements() throws ZKMException, IOException {
        int count = super.exclusionStatements == null ? 0 : super.exclusionStatements.size();
        HashSet hashSet = ZKMUtils.createHashSet();
        ArrayList arrayList = new ArrayList();

        for (int i = 0; i < count; i++) {
            ParameterListStatement parameterListStatement = (ParameterListStatement) super.exclusionStatements.get(i);
            Enumeration enumeration = parameterListStatement.getRenameFilterParameters();

            while (enumeration.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter = (ASTRenameFilterParameter) enumeration.nextElement();
                if (hashSet.add(renameFilterParameter)) {
                    arrayList.add(renameFilterParameter);
                }
            }
        }

        if (super.scriptEnvironment.isVerbose() && arrayList.size() > 0) {
            super.logWriter.println("\tremoveMethodCallsInclude parameters:");

            for (int i = arrayList.size() - 1; i >= 0; i += -1) {
                super.logWriter.println("\t\t" + arrayList.get(i));
            }
        }

        for (int i = arrayList.size() - 1; i >= 0; i += -1) {
            ASTRenameFilterParameter renameFilterParameter2 = (ASTRenameFilterParameter) arrayList.get(i);
            if (this.validateParameter(renameFilterParameter2, "removeMethodCallsInclude")) {
                this.warnHigherLevelSpec(renameFilterParameter2, "removeMethodCallsInclude");
                renameFilterParameter2.applyRemoveMethodCallsInclusion(this);
            }
        }

        int be;
        if (super.unexclusionStatements == null) {
            be = 0;
        } else {
            be = super.unexclusionStatements.size();
        }

        HashMap hashMap = ZKMUtils.createHashMap();
        Vector vector = new Vector();

        for (int i = 0; i < be; i++) {
            ParameterListStatement parameterListStatement1 = (ParameterListStatement) super.unexclusionStatements.get(i);
            Enumeration enumeration1 = parameterListStatement1.getRenameFilterParameters();

            while (enumeration1.hasMoreElements()) {
                ASTRenameFilterParameter renameFilterParameter1 = (ASTRenameFilterParameter) enumeration1.nextElement();
                if (!hashMap.containsKey(renameFilterParameter1)) {
                    hashMap.put(renameFilterParameter1, renameFilterParameter1);
                    vector.addElement(renameFilterParameter1);
                }
            }
        }

        if (super.scriptEnvironment.isVerbose() && vector.size() > 0) {
            super.logWriter.println("\tremoveMethodCallsExclude parameters:");

            for (int i = vector.size() - 1; i >= 0; i += -1) {
                super.logWriter.println("\t\t\"" + vector.elementAt(i) + "\"");
            }
        }

        for (int i = vector.size() - 1; i >= 0; i += -1) {
            ASTRenameFilterParameter renameFilterParameter3 = (ASTRenameFilterParameter) vector.elementAt(i);
            if (this.validateParameter(renameFilterParameter3, "removeMethodCallsExclude")) {
                this.warnHigherLevelSpec(renameFilterParameter3, "removeMethodCallsExclude");
                renameFilterParameter3.applyRemoveMethodCallsExclusion(this);
            }
        }
    }

    public final void markForRemoval(AbstractMethodInfo abstractMethodInfo) {
        if (super.unmatchedMethods.remove(abstractMethodInfo)) {
            super.matchedMethods.add(abstractMethodInfo);
        }
    }

    public boolean validateParameter(ASTRenameFilterParameter renameFilterParameter, String text) {
        boolean flag = true;
        if (!renameFilterParameter.isMethodSpecifier()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' statement is not a method exclusion parameter. It will be ignored.",
                            true
                    );
            flag = false;
        }

        if (renameFilterParameter.isClassSpecifier() && renameFilterParameter.hasLinkClassName()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' statement cannot use the '<link>' syntax. It will be ignored.",
                            true
                    );
            flag = false;
        }

        if (renameFilterParameter.isMethodSpecifier() && renameFilterParameter.hasLinkMethodSignature()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' statement cannot use the '<link>' syntax. It will be ignored.",
                            true
                    );
            flag = false;
        }

        if (renameFilterParameter.isMethodSpecifier() && renameFilterParameter.hasPlusSignatureClasses()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' cannot use the '"
                                    + "+signatureClasses"
                                    + "' keyword. It will be ignored.",
                            true
                    );
            flag = false;
        }

        if (!renameFilterParameter.isContainedInMethodSpec()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' has a '"
                                    + "containedIn"
                                    + "' clause which does not contain a method specification parameter. It will be ignored.",
                            true
                    );
            flag = false;
        }

        if (renameFilterParameter.isContainedInMethodSpec() && renameFilterParameter.containedInHasLinkMethod()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' has a '"
                                    + "containedIn"
                                    + "' clause which uses the '<link>' syntax. It will be ignored.",
                            true
                    );
            flag = false;
        }

        if (renameFilterParameter.isContainedInMethodSpec() && renameFilterParameter.containedInHasPlusSignature()) {
            super.scriptEnvironment
                    .logWarning(
                            "Remove Method Calls : Parameter '"
                                    + renameFilterParameter
                                    + "' in '"
                                    + text
                                    + "' has a '"
                                    + "containedIn"
                                    + "' clause which uses the '"
                                    + "+signatureClasses"
                                    + "' keyword. It will be ignored.",
                            true
                    );
            flag = false;
        }

        return flag;
    }

    public final void unmarkForRemoval(AbstractMethodInfo abstractMethodInfo) {
        if (super.matchedMethods.remove(abstractMethodInfo)) {
            super.unmatchedMethods.add(abstractMethodInfo);
        }
    }

    public final void includeMethodCall(AbstractMethodInfo abstractMethodInfo, MethodBytecode methodBytecode1,
            String text) throws ZKMException, IOException {
        if (this.removalCallers.containsValue(abstractMethodInfo, null)) {}

        if (methodBytecode1 == null) {
            this.removalCallers.removeKey(abstractMethodInfo);
        }

        this.markForRemoval(abstractMethodInfo);
        if (this.removalCallers.addValue(abstractMethodInfo, methodBytecode1) && super.scriptEnvironment.isVerbose() && super.logWriter != null) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("\tMatched for remove method calls inclusion method \"");
            stringBuilder.append(AbstractExclusionSpec.formatMethodWithModifiers(abstractMethodInfo, this));
            stringBuilder.append("\" in class \"");
            stringBuilder.append(this.describeClass(abstractMethodInfo.getOwningClass()));
            StringBuilder stringBuilder1;
            String text2;
            if (methodBytecode1 != null) {
                stringBuilder.append("\" contained in \"");
                stringBuilder.append(AbstractExclusionSpec.formatMethodWithModifiers(methodBytecode1.getMethod(), this));
                stringBuilder.append("\" in class \"");
                stringBuilder.append(this.describeClass(methodBytecode1.getOwningClass()));
                stringBuilder.append("\"");
                stringBuilder1 = stringBuilder;
                text2 = " because of \"";
            } else {
                stringBuilder.append("\" contained in any methods");
                stringBuilder1 = stringBuilder;
                text2 = " because of \"";
            }

            stringBuilder1.append(text2);
            stringBuilder.append(text);
            stringBuilder.append("\"");
            super.logWriter.println(stringBuilder.toString());
        }
    }

    public boolean shouldRemoveCall(AbstractMethodInfo abstractMethodInfo, Object context) {
        return this.removalCallers.containsValue(abstractMethodInfo, null) || this.removalCallers.containsValue(abstractMethodInfo, context);
    }
}
