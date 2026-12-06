package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.AbstractFieldInfo;
import com.zelix.klassmaster.classfile.AbstractMethodInfo;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyQuery;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.obfuscator.exclude.*;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ASTMemberSpecifier extends ZKMScriptSimpleNode
        implements MemberSpecifierMatcher, MemberSpecifierHandler, MemberSpecCollector, AnnotationSpecifierHolder {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public String fieldType;
    public ASTComplexAnnotationSpecifier[] parameterAnnotations;
    public ScriptEnvironment scriptEnvironment;
    public ASTComplexFieldSpecifier fieldSpecifier;
    public String accessLevel;
    public Map modifiers = ZKMUtils.createHashMap(19);
    public List thrownExceptionNames = new ArrayList();
    private ASTComplexMethodSpecifier methodSpecifier;
    private ASTComplexAnnotationSpecifier annotationSpecifier;
    private MethodArgsPattern methodArgsPattern;
    private AccessFlagsSpec accessFlagsSpec;

    public ASTMemberSpecifier() {
        super(152);
    }

    private static void staticInit() {}

    public void buildAccessFlagsSpec() {
        byte value;
        ASTMemberSpecifier memberSpecifier1;
        Map map1;
        if (this.fieldSpecifier != null) {
            value = 3;
            memberSpecifier1 = this;
            map1 = this.modifiers;
        } else {
            value = 4;
            memberSpecifier1 = this;
            map1 = this.modifiers;
        }

        memberSpecifier1.accessFlagsSpec = ASTRenameFilterParameter.buildMemberAccessFlags(map1, value);
    }

    public void setMethodSpecifier(ASTComplexMethodSpecifier complexMethodSpecifier) {
        this.methodSpecifier = complexMethodSpecifier;
    }

    @Override
    public void setFieldType(String text) {
        this.fieldType = text;
    }

    public void addModifier(String text) {
        String statementName = this.getSummarizingStatement().getStatementName();
        int statementLine = this.getSummarizingStatement().getStatementLine();
        if (text.equals("public") || text.equals("protected") || text.equals("private") || text.equals("package")) {
            if (this.accessLevel == null) {
                this.accessLevel = text;
            } else if (!this.accessLevel.equals(text)) {
                this.scriptEnvironment
                        .logWarning(
                                "\""
                                        + text
                                        + "\" appears after \""
                                        + this.accessLevel
                                        + "\" in \""
                                        + statementName
                                        + "\" statement at line "
                                        + statementLine
                                        + ". \""
                                        + text
                                        + "\" ignored.",
                                true
                        );
                return;
            }
        }

        if (this.modifiers.put(text, text) != null) {
            this.scriptEnvironment.logWarning("\"" + text + "\" appears more than once in \"" + statementName + "\" statement at line " + statementLine + ".", true);
        }
    }

    public void setParameterAnnotations(ASTComplexAnnotationSpecifier[] complexAnnotationSpecifiers) {
        this.parameterAnnotations = complexAnnotationSpecifiers;
    }

    @Override
    public void setFieldSpecifier(ASTComplexFieldSpecifier complexFieldSpecifier) {
        this.fieldSpecifier = complexFieldSpecifier;
    }

    @Override
    public void addParameterType(Object context) {
        this.thrownExceptionNames.add(context);
    }

    @Override
    public final boolean hasMatchingMember(ClassFileBase classFileBase,
            ClassHierarchyQuery classHierarchyQuery) throws ZKMException, IOException {
        if (this.fieldSpecifier != null) {
            AbstractFieldInfo[] abstractFieldInfos = classFileBase.getFields();

            for (AbstractFieldInfo abstractFieldInfo : abstractFieldInfos) {
                if (ASTRenameFilterParameter.matchesAccessFlags(abstractFieldInfo.getAccessFlags(), this.accessFlagsSpec)
                        && this.fieldSpecifier.matchesName(AbstractExclusionSpec.getFieldMatchName(abstractFieldInfo))
                        && (
                        this.annotationSpecifier == null
                                || ASTRenameFilterParameter.matchesFieldAnnotations(abstractFieldInfo, this.annotationSpecifier, classHierarchyQuery)
                )
                        && (this.fieldType == null || this.fieldType.equals(AbstractExclusionSpec.getMemberMatchDescriptor(abstractFieldInfo)))) {
                    return true;
                }
            }
        } else {
            AbstractMethodInfo[] abstractMethodInfos = classFileBase.getDeclaredMethods();

            for (AbstractMethodInfo abstractMethodInfo : abstractMethodInfos) {
                if (ASTRenameFilterParameter.matchesAccessFlags(abstractMethodInfo.getAccessFlags(), this.accessFlagsSpec)
                        && this.methodSpecifier.matchesName(AbstractExclusionSpec.getMethodMatchName(abstractMethodInfo))
                        && ASTRenameFilterParameter.matchesArgs(AbstractExclusionSpec.getMemberMatchDescriptor(abstractMethodInfo), this.methodArgsPattern)
                        && (
                        this.annotationSpecifier == null
                                || ASTRenameFilterParameter.matchesMethodAnnotations(abstractMethodInfo, this.annotationSpecifier, classHierarchyQuery)
                )
                        && ASTRenameFilterParameter.matchesParameterAnnotations(
                        abstractMethodInfo, this.parameterAnnotations, this.methodArgsPattern, classHierarchyQuery
                )) {
                    ObservableHolder observableHolder = new ObservableHolder();
                    boolean flag = ASTRenameFilterParameter.matchesThrowsClause(classHierarchyQuery, abstractMethodInfo, this.thrownExceptionNames, observableHolder);
                    if (!observableHolder.isValueNull()) {
                        String text = (String) observableHolder.getValue();
                        SummarizingStatementNode summarizingStatementNode = this.getSummarizingStatement();
                        text = ZKMStringUtils.replaceAll(text, "<0>", this.getSpecText());
                        text = ZKMStringUtils.replaceAll(text, "<1>", summarizingStatementNode.getStatementName());
                        text = ZKMStringUtils.replaceAll(text, "<2>", String.valueOf(summarizingStatementNode.getStatementLine()));
                        this.scriptEnvironment.logWarning(text);
                    }

                    if (flag) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public void setMethodArgsPattern(MethodArgsPattern methodArgsPattern1) {
        this.methodArgsPattern = methodArgsPattern1;
    }

    @Override
    public void setAnnotationSpecifier(ASTComplexAnnotationSpecifier complexAnnotationSpecifier) {
        this.annotationSpecifier = complexAnnotationSpecifier;
    }

    @Override
    public void execute(Object context, Object scriptEnvironment2) throws ZKMException, IOException {
        this.scriptEnvironment = (ScriptEnvironment) scriptEnvironment2;
        int count = this.jjtGetNumChildren();

        for (int i = 0; i < count; i++) {
            this.jjtGetChild(i).execute(this, this.scriptEnvironment);
        }

        this.buildAccessFlagsSpec();
    }

    @Override
    public String getSpecText() {
        ASTMemberSpecifier memberSpecifier1 = this;
        if (this.fieldSpecifier != null) {
            return ASTRenameFilterParameter.formatFieldSpec(this.annotationSpecifier, this.accessFlagsSpec, this.fieldType, this.fieldSpecifier);
        }

        memberSpecifier1 = this;

        return ASTRenameFilterParameter.formatMethodSpec(
                memberSpecifier1.annotationSpecifier,
                this.accessFlagsSpec,
                this.methodSpecifier,
                this.methodArgsPattern,
                this.parameterAnnotations,
                this.thrownExceptionNames
        );
    }
}
