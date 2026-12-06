package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.obfuscator.exclude.AccessFlagsSpec;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ZKMScriptTokenMgrError;
import com.zelix.klassmaster.script.parser.ZKMScriptParseException;
import com.zelix.klassmaster.script.parser.ZKMScriptParser;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.script.parser.ast.ASTComplexAnnotationSpecifier;
import com.zelix.klassmaster.script.parser.ast.ASTContainingClause;
import com.zelix.klassmaster.script.parser.ast.ASTRenameFilterParameter;
import com.zelix.klassmaster.util.ChangeObservable;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class RenameFilterModel extends ChangeObservable {
    public List interfaceNames = new ArrayList();
    public List parameterTypes = new ArrayList();
    public List throwsNames = new ArrayList();
    public AccessFlagsSpec classAccessFlags;
    public AccessFlagsSpec memberAccessFlags;
    public String archivePattern;
    public List packageNames;
    public boolean packageNameOnly;
    public boolean excludeContainingPackage;
    public List searchNames;
    public String className;
    public boolean excludeContainingClass;
    public ASTContainingClause containingClause;
    public String superclassName;
    public String classAnnotation;
    public String fieldName;
    public String fieldType;
    public String methodName;
    public String linkedMethodName;
    public String memberAnnotation;
    public boolean includeSignatureClasses;
    public int parameterKind;
    public ScriptEnvironment scriptEnvironment;

    public RenameFilterModel(ASTRenameFilterParameter renameFilterParameter) {
        if (renameFilterParameter.classAccessFlags != null) {
            this.classAccessFlags = (AccessFlagsSpec) renameFilterParameter.classAccessFlags.clone();
        }

        if (renameFilterParameter.memberAccessFlags != null) {
            this.memberAccessFlags = (AccessFlagsSpec) renameFilterParameter.memberAccessFlags.clone();
        }

        this.archivePattern = renameFilterParameter.archivePathPattern;
        this.packageNames = renameFilterParameter.getPackageSegments();
        if (renameFilterParameter.packagePattern != null) {
            this.packageNameOnly = renameFilterParameter.packagePattern.hasDotSuffix();
            this.excludeContainingPackage = renameFilterParameter.packagePattern.hasCaretTag();
        }

        if (renameFilterParameter.packagePattern != null) {}

        this.searchNames = ZKMUtils.copyArrayList(renameFilterParameter.linkPackageNames);
        if (renameFilterParameter.linkClassName != null) {
            this.className = renameFilterParameter.linkClassName;
        } else if (renameFilterParameter.classNamePattern != null) {
            this.className = renameFilterParameter.classNamePattern.getSpecText();
            this.excludeContainingClass = renameFilterParameter.classNamePattern.hasCaretTag();
            if (this.excludeContainingClass) {
                this.className = this.className.substring(0, this.className.length() - 1);
            }
        }

        if (renameFilterParameter.containingClause != null) {
            this.containingClause = renameFilterParameter.containingClause;
        }

        if (renameFilterParameter.extendsClassName != null) {
            this.superclassName = ASTRenameFilterParameter.toDottedName(renameFilterParameter.extendsClassName);
        }

        if (renameFilterParameter.implementsNames != null) {
            for (int i = 0; i < renameFilterParameter.implementsNames.size(); i++) {
                String text = (String) renameFilterParameter.implementsNames.get(i);
                this.interfaceNames.add(ASTRenameFilterParameter.toDottedName(text));
            }
        }

        if (renameFilterParameter.classAnnotation != null) {
            this.classAnnotation = renameFilterParameter.classAnnotation.getSpecText();
            if (this.classAnnotation.startsWith("@")) {
                this.classAnnotation = this.classAnnotation.substring(1);
            }
        }

        if (renameFilterParameter.fieldSpecifier != null) {
            this.fieldName = renameFilterParameter.fieldSpecifier.getSpecText();
        }

        if (renameFilterParameter.fieldType != null) {
            this.fieldType = ASTRenameFilterParameter.toJavaTypeName(renameFilterParameter.fieldType);
        }

        if (renameFilterParameter.methodSpecifier != null) {
            this.methodName = renameFilterParameter.methodSpecifier.getSpecText();
        }

        this.linkedMethodName = renameFilterParameter.linkMethodSignature;
        if (renameFilterParameter.argsPattern != null && renameFilterParameter.argsPattern.argsText.length() > 0) {
            String text2 = ASTRenameFilterParameter.formatArgsWithAnnotations(renameFilterParameter.argsPattern, (ASTComplexAnnotationSpecifier[]) null);
            StringTokenizer stringTokenizer = new StringTokenizer(text2, ",");

            while (stringTokenizer.hasMoreTokens()) {
                this.parameterTypes.add(stringTokenizer.nextToken());
            }
        }

        if (renameFilterParameter.memberAnnotation != null) {
            this.memberAnnotation = renameFilterParameter.memberAnnotation.getSpecText();
            if (this.memberAnnotation.startsWith("@")) {
                this.memberAnnotation = this.memberAnnotation.substring(1);
            }
        }

        RenameFilterModel renameFilterModel1;
        boolean flag;
        if (renameFilterParameter.throwsTypes != null) {
            for (int i = 0; i < renameFilterParameter.throwsTypes.size(); i++) {
                String text3 = (String) renameFilterParameter.throwsTypes.get(i);
                this.throwsNames.add(ASTRenameFilterParameter.toDottedName(text3));
            }

            renameFilterModel1 = this;
            flag = renameFilterParameter.plusSignatureClasses;
        } else {
            renameFilterModel1 = this;
            flag = renameFilterParameter.plusSignatureClasses;
        }

        renameFilterModel1.includeSignatureClasses = flag;
        this.parameterKind = renameFilterParameter.specifierKind;
        this.scriptEnvironment = renameFilterParameter.scriptEnvironment;
    }

    public static void executeFilterParameter(ScriptEnvironment scriptEnvironment1,
            String text) throws ZKMException, IOException {
        BufferedReader bufferedReader = new BufferedReader(new StringReader(text + ";"));
        ZKMScriptParser zkmScriptParser = new ZKMScriptParser(bufferedReader);

        try {
            zkmScriptParser.SingleRenameFilterParameter().execute(null, scriptEnvironment1);
        } catch (ZKMScriptParseException zkmScriptParseException) {
            throw new ZKMProcessingException(zkmScriptParseException.getMessage());
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            throw new ZKMProcessingException(zkmScriptTokenMgrError.getMessage());
        }
    }

    public boolean isLinkedClass() {
        return this.parameterKind == 2 && this.className.contains("<link>");
    }

    public void setMemberProtected(Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.requireProtected();
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNotTransient(boolean transientForbidden) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(2);
        }

        this.memberAccessFlags.setTransientForbidden(transientForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public String getLinkPrefix() {
        return this.className.substring(0, this.className.indexOf("<link>"));
    }

    public void setMemberTransient(boolean transientRequired) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(2);
        }

        this.memberAccessFlags.setTransientRequired(transientRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public void setClassNotFinal(boolean finalForbidden) throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.setFinalForbidden(finalForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberStatic(boolean staticRequired, Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.setStaticRequired(staticRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public String getPackagePattern() {
        StringBuffer stringBuffer = new StringBuffer();
        int count = this.packageNames.size();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                stringBuffer.append((String) this.packageNames.get(i) + ".");
            }
        }

        return stringBuffer.toString();
    }

    public void setPackagePattern(String text) throws ZKMException, IOException {
        StringTokenizer stringTokenizer = new StringTokenizer(text, ".");
        this.packageNames = new ArrayList();

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken().trim();
            this.packageNames.add(text2);
        }

        this.setChanged();
        this.notifyObservers();
    }

    public String getMethodName() {
        return this.methodName;
    }

    public void setMethodName(String text) throws ZKMException, IOException {
        this.methodName = text;
        this.setChanged();
        this.notifyObservers();
    }

    public String getFieldType() {
        return this.fieldType;
    }

    public void setFieldType(String text) throws ZKMException, IOException {
        this.fieldType = text;
        this.setChanged();
        this.notifyObservers();
    }

    public String getParameterTypesText() {
        StringBuffer stringBuffer = new StringBuffer();
        if (this.parameterTypes != null) {
            int index = 0;
            int index2 = 0;

            for (List list1 = this.parameterTypes; index2 < list1.size(); list1 = this.parameterTypes) {
                stringBuffer.append((String) this.parameterTypes.get(index));
                if (index < this.parameterTypes.size() - 1) {
                    stringBuffer.append(", ");
                }

                index2 = ++index;
            }
        }

        return stringBuffer.toString();
    }

    public void setClassPublic() throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.requirePublic();
        this.setChanged();
        this.notifyObservers();
    }

    public void setInterfaceNames(String text) throws ZKMException, IOException {
        StringTokenizer stringTokenizer = new StringTokenizer(text, ",");
        this.interfaceNames = new ArrayList();

        while (stringTokenizer.hasMoreTokens()) {
            this.interfaceNames.add(stringTokenizer.nextToken().trim());
        }

        this.setChanged();
        this.notifyObservers();
    }

    public void setClassNotAbstract(boolean abstractForbidden) throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.setAbstractForbidden(abstractForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberFinal(boolean finalRequired, Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.setFinalRequired(finalRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public String getThrowsText() {
        if (this.throwsNames != null && this.throwsNames.size() > 0) {
            StringBuffer stringBuffer = new StringBuffer();
            int index = 0;
            int index2 = 0;

            for (List list1 = this.throwsNames; index2 < list1.size(); list1 = this.throwsNames) {
                stringBuffer.append((String) this.throwsNames.get(index));
                if (index < this.throwsNames.size() - 1) {
                    stringBuffer.append(", ");
                }

                index2 = ++index;
            }

            return stringBuffer.toString();
        }
        return "";
    }

    public void setMemberNotSynchronized(boolean synchronizedForbidden) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(3);
        }

        this.memberAccessFlags.setSynchronizedForbidden(synchronizedForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberPrivate(Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.requirePrivate();
        this.setChanged();
        this.notifyObservers();
    }

    public ScriptEnvironment getScriptEnvironment() {
        return this.scriptEnvironment;
    }

    public String getSuperclassName() {
        return this.superclassName != null ? this.superclassName : "";
    }

    public void setSuperclassName(String text) throws ZKMException, IOException {
        this.superclassName = text;
        this.setChanged();
        this.notifyObservers();
    }

    public String getTextBeforeLink(String text) {
        return text.substring(0, text.indexOf("<link>"));
    }

    public void setMemberAbstract(boolean abstractRequired) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(3);
        }

        this.memberAccessFlags.setAbstractRequired(abstractRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public boolean isExcludeContainingPackage() {
        return this.excludeContainingPackage;
    }

    public void setExcludeContainingPackage(boolean excludeContainingPackage) throws ZKMException, IOException {
        this.excludeContainingPackage = excludeContainingPackage;
        this.setChanged();
        this.notifyObservers();
    }

    public void setLinkedClassSuffix(String text) throws ZKMException, IOException {
        this.className = "<link>" + text;
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNotVolatile(boolean volatileForbidden) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(2);
        }

        this.memberAccessFlags.setVolatileForbidden(volatileForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public void setClassFinal(boolean finalRequired) throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.setFinalRequired(finalRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNotAbstract(boolean abstractForbidden) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(3);
        }

        this.memberAccessFlags.setAbstractForbidden(abstractForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public final String toScriptText() {
        java.lang.StringBuilder stringBuilder9 = null;
        java.util.List list2 = null;
        int index = 0;
        int bj = 0;
        java.lang.StringBuilder stringBuilder2 = null;
        java.lang.StringBuilder stringBuilder1 = null;
        int value;
        StringBuilder stringBuilder;
        RenameFilterModel renameFilterModel1;
        int flowControlKey = ZKMScriptSimpleNode.getFlowControlKey();
        stringBuilder = new StringBuilder();
        value = flowControlKey;
        renameFilterModel1 = this;
        if (this.classAnnotation != null) {
            renameFilterModel1 = this;

            if (this.classAnnotation.length() > 0) {
                String text;
                label450:
                {
                    String text2 = this.classAnnotation;
                    text = "@";
                    if (this.classAnnotation.startsWith("@")) {
                        stringBuilder1 = stringBuilder;
                        text = this.classAnnotation;
                        break label450;
                    }

                    text2 = this.classAnnotation;
                    text = "(";

                    if (!text2.startsWith(text)) {
                        stringBuilder.append('@');
                        stringBuilder1 = stringBuilder;
                        text = this.classAnnotation;
                    } else {
                        stringBuilder1 = stringBuilder;
                        text = this.classAnnotation;
                    }
                }

                stringBuilder1.append(text);
                stringBuilder.append(" ");
            }
        }

        renameFilterModel1 = this;

        label442:
        {
            if (renameFilterModel1.classAccessFlags == null) {
                break label442;
            }

            renameFilterModel1 = this;

            if (renameFilterModel1.isClassPackagePrivate()) {
                stringBuilder.append("package ");
            }
        }

        String text3;
        label436:
        {
            AccessFlagsSpec accessFlagsSpec1;
            if (this.classAccessFlags == null) {
                text3 = "";
                break label436;
            }

            accessFlagsSpec1 = this.classAccessFlags;

            text3 = accessFlagsSpec1.toSpecString();
        }

        int index2;
        label430:
        {
            stringBuilder.append(text3);
            index2 = this.packageNames.size();
            if (this.archivePattern == null) {
                break label430;
            }

            stringBuilder.append("\"");
            stringBuilder.append(this.archivePattern);
            stringBuilder.append("\"");

            stringBuilder.append("!");
        }

        label459:
        {
            label461:
            {
                int bh = index2;
                if (index2 <= 0) {
                    break label461;
                }

                bh = 0;

                int bc = bh;

                while (bc < index2) {
                    stringBuilder2 = stringBuilder.append((String) this.packageNames.get(bc) + '.');

                    bc++;
                }

                if (this.packageNameOnly) {
                    stringBuilder.append(".");
                }

                renameFilterModel1 = this;

                if (renameFilterModel1.excludeContainingPackage) {
                    stringBuilder.append("^");
                }
            }

            renameFilterModel1 = this;

            if (renameFilterModel1.className != null) {
                stringBuilder.append(this.className);
                renameFilterModel1 = this;

                if (this.excludeContainingClass) {
                    stringBuilder.append("^");
                }
            }

            renameFilterModel1 = this;

            if (renameFilterModel1.containingClause != null) {
                stringBuilder.append(' ' + this.containingClause.toScriptText());
            }

            renameFilterModel1 = this;

            if (renameFilterModel1.superclassName != null) {
                renameFilterModel1 = this;

                if (this.superclassName.length() > 0) {
                    stringBuilder.append(" extends " + this.superclassName);
                }
            }

            renameFilterModel1 = this;

            List list1 = renameFilterModel1.interfaceNames;
            if (renameFilterModel1.interfaceNames.size() > 0) {
                stringBuilder.append(" implements ");
                int bd = 0;
                int bi = 0;

                for (List list3 = this.interfaceNames; bi < list3.size(); list3 = this.interfaceNames) {
                    stringBuilder.append((String) this.interfaceNames.get(bd));
                    bj = bd;

                    if (bd < this.interfaceNames.size() - 1) {
                        stringBuilder.append(", ");
                    }

                    bd++;

                    bi = bd;
                }
            }

            list1 = this.searchNames;

            bj = list1.size();

            if (bj > 0) {
                stringBuilder.append(" search ");
                int be = 0;
                int bk = 0;

                for (List list4 = this.searchNames; bk < list4.size(); list4 = this.searchNames) {
                    stringBuilder2 = stringBuilder;
                    text3 = (String) this.searchNames.get(be);

                    stringBuilder.append(text3);
                    if (be < this.searchNames.size() - 1) {
                        stringBuilder.append(", ");
                    }

                    be++;

                    bk = be;
                }
            }

            renameFilterModel1 = this;

            if (renameFilterModel1.memberAnnotation != null) {
                renameFilterModel1 = this;

                if (this.memberAnnotation.length() > 0 && value != 0) {
                    stringBuilder.append(" ");
                    StringBuilder stringBuilder3;
                    if (!this.memberAnnotation.startsWith("@")) {
                        if (!this.memberAnnotation.startsWith("(")) {
                            stringBuilder.append('@');
                            stringBuilder3 = stringBuilder;
                            text3 = this.memberAnnotation;
                        } else {
                            stringBuilder3 = stringBuilder;
                            text3 = this.memberAnnotation;
                        }
                    } else {
                        stringBuilder3 = stringBuilder;
                        text3 = this.memberAnnotation;
                    }

                    stringBuilder3.append(text3);
                    stringBuilder.append(" ");
                }
            }

            renameFilterModel1 = this;

            if (renameFilterModel1.memberAccessFlags != null) {
                index = stringBuilder.length();
                if (index > 0) {
                    index = stringBuilder.charAt(stringBuilder.length() - 1);

                    if (index != 32) {
                        stringBuilder.append(" ");
                    }
                }

                index = ((this.isMemberPackagePrivate()) ? 1 : 0);

                if (index != 0) {
                    stringBuilder.append("package ");
                }
            }

            stringBuilder2 = stringBuilder;

            AccessFlagsSpec accessFlagsSpec2;
            if (this.memberAccessFlags == null) {
                text3 = "";
                break label459;
            }

            accessFlagsSpec2 = this.memberAccessFlags;

            text3 = accessFlagsSpec2.toSpecString();
        }

        stringBuilder2.append(text3);
        if (this.fieldType != null && value != 0) {
            StringBuilder stringBuilder4;
            if (stringBuilder.length() > 0) {

                if (stringBuilder.charAt(stringBuilder.length() - 1) != ' ') {
                    stringBuilder.append(' ');
                    stringBuilder4 = stringBuilder;
                    text3 = this.fieldType;
                } else {
                    stringBuilder4 = stringBuilder;
                    text3 = this.fieldType;
                }
            } else {
                stringBuilder4 = stringBuilder;
                text3 = this.fieldType;
            }

            stringBuilder4.append(text3);
        }

        renameFilterModel1 = this;

        if (renameFilterModel1.fieldName != null && value != 0) {
            StringBuilder stringBuilder5;
            if (stringBuilder.length() > 0) {

                if (stringBuilder.charAt(stringBuilder.length() - 1) != ' ') {
                    stringBuilder.append(' ');
                    stringBuilder5 = stringBuilder;
                    text3 = this.fieldName;
                } else {
                    stringBuilder5 = stringBuilder;
                    text3 = this.fieldName;
                }
            } else {
                stringBuilder5 = stringBuilder;
                text3 = this.fieldName;
            }

            stringBuilder5.append(text3);
        }

        renameFilterModel1 = this;

        label476:
        {
            label477:
            {
                if (renameFilterModel1.linkedMethodName != null) {
                    break label477;
                }

                renameFilterModel1 = this;

                if (renameFilterModel1.methodName == null) {
                    break label476;
                }
            }

            label478:
            {
                StringBuilder stringBuilder6 = stringBuilder;
                if (stringBuilder.length() <= 0) {
                    break label478;
                }

                stringBuilder6 = stringBuilder;

                if (value != 0 && stringBuilder6.charAt(stringBuilder.length() - 1) != ' ') {
                    stringBuilder.append(" ");
                }
            }

            label276:
            {
                StringBuilder stringBuilder7;
                if (this.linkedMethodName != null) {
                    stringBuilder.append(this.linkedMethodName);
                    break label276;
                }
                stringBuilder7 = stringBuilder;
                text3 = this.methodName;

                stringBuilder7.append(text3);
            }

            StringBuilder stringBuilder8 = stringBuilder;
            char bo = '(';
            stringBuilder.append('(');
            if (this.parameterTypes != null) {
                list2 = this.parameterTypes;

                if (this.parameterTypes.size() > 0) {
                    int bf = 0;
                    int bm = 0;

                    for (List list5 = this.parameterTypes; bm < list5.size(); list5 = this.parameterTypes) {

                        stringBuilder.append((String) this.parameterTypes.get(bf));
                        if (bf < this.parameterTypes.size() - 1) {
                            stringBuilder.append(", ");
                        }

                        bf++;

                        bm = bf;
                    }
                }
            }

            stringBuilder8 = stringBuilder;
            bo = ')';

            stringBuilder8.append(bo);

            renameFilterModel1 = this;

            list2 = this.throwsNames;

            if (list2.size() > 0) {
                stringBuilder.append(" throws ");
                int bg = 0;
                int bn = bg;

                for (List list6 = this.throwsNames; bn < list6.size(); list6 = this.throwsNames) {
                    stringBuilder9 = stringBuilder;
                    text3 = (String) this.throwsNames.get(bg);

                    stringBuilder.append(text3);
                    if (bg < this.throwsNames.size() - 1) {
                        stringBuilder.append(", ");
                    }

                    bg++;

                    bn = bg;
                }
            }
        }

        renameFilterModel1 = this;

        if (!renameFilterModel1.includeSignatureClasses) {
            return stringBuilder.toString();
        }

        stringBuilder9 = stringBuilder;
        text3 = " +signatureClasses";

        stringBuilder9.append(text3);
        return stringBuilder.toString();
    }

    public String getMemberAnnotation() {
        return this.memberAnnotation != null ? this.memberAnnotation : "";
    }

    public void setMemberAnnotation(String text) throws ZKMException, IOException {
        String text2 = text;
        if (text2.startsWith("@")) {
            text2 = text2.substring(1);
            this.memberAnnotation = text2;
        } else {
            this.memberAnnotation = text2;
        }

        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberSynchronized(boolean synchronizedRequired) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(3);
        }

        this.memberAccessFlags.setSynchronizedRequired(synchronizedRequired);
        this.setChanged();
        this.notifyObservers();
    }

    @Override
    public String toString() {
        return this.toScriptText();
    }

    public void setThrowsNames(String text) throws ZKMException, IOException {
        StringTokenizer stringTokenizer = new StringTokenizer(text, ",");
        this.throwsNames = new ArrayList();

        while (stringTokenizer.hasMoreTokens()) {
            this.throwsNames.add(stringTokenizer.nextToken().trim());
        }

        this.setChanged();
        this.notifyObservers();
    }

    public boolean isExcludeContainingClass() {
        return this.excludeContainingClass;
    }

    public void setExcludeContainingClass(boolean excludeContainingClass) throws ZKMException, IOException {
        this.excludeContainingClass = excludeContainingClass;
        this.setChanged();
        this.notifyObservers();
    }

    public boolean isClassExcluded() {
        return this.parameterKind == 2 || this.excludeContainingClass;
    }

    public String getClassAnnotation() {
        return this.classAnnotation != null ? this.classAnnotation : "";
    }

    public void setClassAnnotation(String text) throws ZKMException, IOException {
        String text2 = text;
        if (text2.startsWith("@")) {
            text2 = text2.substring(1);
            this.classAnnotation = text2;
        } else {
            this.classAnnotation = text2;
        }

        this.setChanged();
        this.notifyObservers();
    }

    public void clearClassAccess() throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.clearRequiredAccess();
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNotFinal(boolean finalForbidden, Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.setFinalForbidden(finalForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public String buildDescription(int value) {
        String text;
        String text2;
        switch (value) {
            case 1:
                text = "Exclude the name of ";
                text2 = "Also exclude the name of ";
                break;
            case 2:
                text = "Exclude ";
                text2 = "Also exclude ";
                break;
            case 3:
                text = "Exclude references to ";
                text2 = "Also exclude references to ";
                break;
            default:
                text = "Exclude the name of ";
                text2 = "Also exclude the name of ";
        }

        int index = 1;
        char bc = 'a';
        StringBuilder stringBuilder = new StringBuilder();
        switch (this.parameterKind) {
            case 1:
                stringBuilder.append(text + "all packages:" + HiddenOptionFlags.LINE_SEPARATOR);
                if (this.packageNames != null && this.packageNames.size() > 0) {
                    stringBuilder.append("\t" + index + ") that match \"" + this.getPackagePattern() + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }
                break;
            case 2:
                if (this.isLinkedClass()) {
                    if (this.hasLinkPrefix()) {
                        stringBuilder.append(
                                "Exclude the prefix \""
                                        + this.getLinkPrefix()
                                        + "\" and the suffix \""
                                        + this.getLinkSuffix()
                                        + "\" from being renamed and link the non-prefix and non-suffix parts of the name in all classes:"
                                        + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    } else {
                        stringBuilder.append(
                                "Exclude the suffix \""
                                        + this.getLinkSuffix()
                                        + "\" from being renamed and link the non-suffix part of the name in all classes:"
                                        + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    }

                    if (this.classAnnotation != null) {
                        stringBuilder.append(
                                "\t" + index++ + ") that are annotated by a class matching \"" + this.classAnnotation + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    }

                    if (this.packageNames != null && this.packageNames.size() > 0) {
                        stringBuilder.append(
                                "\t" + index++ + ") that are in a package that matches \"" + this.getPackagePattern() + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    } else {
                        stringBuilder.append("\t" + index++ + ") that are not in a package" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    if (this.hasLinkPrefix()) {
                        stringBuilder.append(
                                "\t"
                                        + index++
                                        + ") with a name that starts with \""
                                        + this.getLinkPrefix()
                                        + "\" and ends with \""
                                        + this.getLinkSuffix()
                                        + "\""
                                        + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    } else {
                        stringBuilder.append("\t" + index++ + ") with a name that ends with \"" + this.getLinkSuffix() + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    String superclassName2 = this.getSuperclassName();
                    if (superclassName2.length() > 0) {
                        stringBuilder.append("\t" + index++ + ") that extend \"" + superclassName2 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    String interfaceNamesText = this.getInterfaceNamesText();
                    if (interfaceNamesText.length() > 0) {
                        stringBuilder.append("\t" + index + ") that implement \"" + interfaceNamesText + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }
                } else {
                    stringBuilder.append(text + "all classes:" + HiddenOptionFlags.LINE_SEPARATOR);
                    if (this.classAnnotation != null) {
                        stringBuilder.append(
                                "\t" + index++ + ") that are annotated by a class matching \"" + this.classAnnotation + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    }

                    String classAccessText = this.getClassAccessText();
                    if (classAccessText.length() > 0) {
                        stringBuilder.append("\t" + index++ + ") that are \"" + classAccessText + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    if (this.packageNames != null && this.packageNames.size() > 0) {
                        stringBuilder.append(
                                "\t" + index++ + ") that are in a package that matches \"" + this.getPackagePattern() + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                        );
                    } else {
                        stringBuilder.append("\t" + index++ + ") that are not in a package" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    stringBuilder.append("\t" + index++ + ") with a name that matches \"" + this.className + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    String containingText = this.getContainingText();
                    if (containingText.length() > 0) {
                        stringBuilder.append("\t" + index++ + ") that contains fields or methods matching \"" + containingText + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    String superclassName3 = this.getSuperclassName();
                    if (superclassName3.length() > 0) {
                        stringBuilder.append("\t" + index++ + ") that extend \"" + superclassName3 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }

                    String interfaceNamesText2 = this.getInterfaceNamesText();
                    if (interfaceNamesText2.length() > 0) {
                        stringBuilder.append("\t" + index + ") that implement \"" + interfaceNamesText2 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }
                }

                if (this.packageNames != null && this.packageNames.size() > 0 && this.excludeContainingPackage) {
                    stringBuilder.append(text2 + "any package containing a matching class" + HiddenOptionFlags.LINE_SEPARATOR);
                }
                break;
            case 3:
                stringBuilder.append(text + "all fields:" + HiddenOptionFlags.LINE_SEPARATOR);
                String memberAccessText = this.getMemberAccessText();
                if (this.memberAnnotation != null) {
                    stringBuilder.append(
                            "\t" + index++ + ") that are annotated by a class matching \"" + this.memberAnnotation + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                    );
                }

                if (memberAccessText.length() > 0) {
                    stringBuilder.append("\t" + index++ + ") that are \"" + memberAccessText + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.fieldType != null && this.fieldType.length() > 0) {
                    stringBuilder.append("\t" + index++ + ") that are of type \"" + this.fieldType + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                stringBuilder.append("\t" + index++ + ") that have a name matching \"" + this.fieldName + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                stringBuilder.append("\t" + index + ") that are contained within a class:" + HiddenOptionFlags.LINE_SEPARATOR);
                if (this.classAnnotation != null) {
                    StringBuilder stringBuilder1 = new StringBuilder().append("\t\t");
                    bc = 'b';
                    stringBuilder.append(
                            stringBuilder1.append('a')
                                    .append(") that is annotated by a class matching \"")
                                    .append(this.classAnnotation)
                                    .append("\"")
                                    .append(HiddenOptionFlags.LINE_SEPARATOR)
                                    .toString()
                    );
                }

                String classAccessText2 = this.getClassAccessText();
                if (classAccessText2.length() > 0) {
                    stringBuilder.append("\t\t" + bc++ + ") that is \"" + classAccessText2 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.packageNames != null && this.packageNames.size() > 0) {
                    stringBuilder.append(
                            "\t\t" + bc++ + ") that is in a package that matches \"" + this.getPackagePattern() + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                    );
                } else {
                    stringBuilder.append("\t\t" + bc++ + ") that is not in a package" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                stringBuilder.append("\t\t" + bc++ + ") with a name that matches \"" + this.className + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                String superclassName4 = this.getSuperclassName();
                if (superclassName4.length() > 0) {
                    stringBuilder.append("\t\t" + bc++ + ") that extends \"" + superclassName4 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                String interfaceNamesText3 = this.getInterfaceNamesText();
                if (interfaceNamesText3.length() > 0) {
                    stringBuilder.append("\t\t" + bc + ") that implements \"" + interfaceNamesText3 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.packageNames != null && this.packageNames.size() > 0 && this.excludeContainingPackage) {
                    stringBuilder.append(text2 + "any package containing a class containing a matching field" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.excludeContainingClass) {
                    stringBuilder.append(text2 + "any class containing a matching field" + HiddenOptionFlags.LINE_SEPARATOR);
                }
                break;
            case 4:
                if (this.isLinkedMethod()) {
                    stringBuilder.append(
                            "Exclude the suffix \""
                                    + this.getTextBeforeLink(this.linkedMethodName)
                                    + "\" from being renamed in all methods:"
                                    + HiddenOptionFlags.LINE_SEPARATOR
                    );
                } else {
                    stringBuilder.append(text + "all methods:" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.memberAnnotation != null) {
                    stringBuilder.append(
                            "\t" + index++ + ") that are annotated by a class matching \"" + this.memberAnnotation + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                    );
                }

                String memberAccessText2 = this.getMemberAccessText();
                String text3;
                if (memberAccessText2.length() > 0) {
                    stringBuilder.append("\t" + index++ + ") that are \"" + memberAccessText2 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    text3 = this.linkedMethodName;
                } else {
                    text3 = this.linkedMethodName;
                }

                if (text3 != null) {
                    stringBuilder.append(
                            "\t"
                                    + index++
                                    + ") that have a name matching starting with \""
                                    + this.getTextBeforeLink(this.linkedMethodName)
                                    + "\""
                                    + HiddenOptionFlags.LINE_SEPARATOR
                    );
                } else {
                    stringBuilder.append("\t" + index++ + ") that have a name matching \"" + this.methodName + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                String parameterTypesText = this.getParameterTypesText();
                if (parameterTypesText.length() > 0) {
                    if (parameterTypesText.equals("*")) {
                        stringBuilder.append("\t" + index++ + ") that have any argument types" + HiddenOptionFlags.LINE_SEPARATOR);
                    } else {
                        stringBuilder.append("\t" + index++ + ") that have arguments matching \"" + parameterTypesText + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                    }
                } else {
                    stringBuilder.append("\t" + index++ + ") that have no arguments" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                String throwsText = this.getThrowsText();
                if (throwsText.length() > 0) {
                    stringBuilder.append("\t" + index++ + ") that throw \"" + throwsText + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                stringBuilder.append("\t" + index + ") that are contained within a class:" + HiddenOptionFlags.LINE_SEPARATOR);
                if (this.classAnnotation != null) {
                    stringBuilder.append(
                            "\t\t" + bc++ + ") that is annotated by a class matching \"" + this.classAnnotation + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                    );
                }

                String classAccessText3 = this.getClassAccessText();
                if (classAccessText3.length() > 0) {
                    stringBuilder.append("\t\t" + bc++ + ") that is \"" + classAccessText3 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.packageNames != null && this.packageNames.size() > 0) {
                    stringBuilder.append(
                            "\t\t" + bc++ + ") that is in a package that matches \"" + this.getPackagePattern() + "\"" + HiddenOptionFlags.LINE_SEPARATOR
                    );
                } else {
                    stringBuilder.append("\t\t" + bc++ + ") that is not in a package" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                stringBuilder.append("\t\t" + bc++ + ") with a name that matches \"" + this.className + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                String superclassName5 = this.getSuperclassName();
                if (superclassName5.length() > 0) {
                    stringBuilder.append("\t\t" + bc++ + ") that extends \"" + superclassName5 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                String interfaceNamesText4 = this.getInterfaceNamesText();
                if (interfaceNamesText4.length() > 0) {
                    stringBuilder.append("\t\t" + bc + ") that implements \"" + interfaceNamesText4 + "\"" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.packageNames != null && this.packageNames.size() > 0 && this.excludeContainingPackage) {
                    stringBuilder.append(text2 + "any package containing a class containing a matching method" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.excludeContainingClass) {
                    stringBuilder.append(text2 + "any class containing a matching method" + HiddenOptionFlags.LINE_SEPARATOR);
                }

                if (this.isLinkedMethod()) {
                    stringBuilder.append(
                            "Also rename the non-prefix part of the method name to match that of any corresponding field name in the class"
                                    + HiddenOptionFlags.LINE_SEPARATOR
                    );
                }

                if (this.includeSignatureClasses) {
                    stringBuilder.append(text2 + "any class that appears in the method arguments" + HiddenOptionFlags.LINE_SEPARATOR);
                }
        }

        if (value == 3) {
            stringBuilder.append(
                    "Note that the ZKM Script language also allows you to specify the reference obfuscation"
                            + HiddenOptionFlags.LINE_SEPARATOR
                            + "based upon the methods from which the references are made."
                            + HiddenOptionFlags.LINE_SEPARATOR
            );
        }

        return stringBuilder.toString();
    }

    public String getContainingText() {
        return this.containingClause != null ? this.containingClause.toScriptText().substring("containing".length()) : "";
    }

    public void setClassNotInterface(boolean interfaceForbidden) throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.setInterfaceForbidden(interfaceForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNative(boolean nativeRequired) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(3);
        }

        this.memberAccessFlags.setNativeRequired(nativeRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNotNative(boolean nativeForbidden) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(3);
        }

        this.memberAccessFlags.setNativeForbidden(nativeForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public void clearMemberAccess(Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.clearRequiredAccess();
        this.setChanged();
        this.notifyObservers();
    }

    public void setParameterTypes(String text) throws ZKMException, IOException {
        StringTokenizer stringTokenizer = new StringTokenizer(text, ",");
        this.parameterTypes = new ArrayList();

        while (stringTokenizer.hasMoreTokens()) {
            this.parameterTypes.add(stringTokenizer.nextToken().trim());
        }

        this.setChanged();
        this.notifyObservers();
    }

    public String getLinkSuffix() {
        return this.className.substring(this.className.indexOf("<link>") + "<link>".length());
    }

    public String getMemberAccessText() {
        StringBuffer stringBuffer = new StringBuffer();
        if (this.isMemberPackagePrivate()) {
            stringBuffer.append("package ");
        }

        stringBuffer.append(this.memberAccessFlags != null ? this.memberAccessFlags.toSpecString() : "");
        return stringBuffer.toString();
    }

    public void setClassInterface(boolean interfaceRequired) throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.setInterfaceRequired(interfaceRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public boolean isMemberPackagePrivate() {
        int flowControlKey = ZKMScriptSimpleNode.getFlowControlKey();
        RenameFilterModel renameFilterModel1 = this;
        if (this.memberAccessFlags == null) {
            return false;
        }

        renameFilterModel1 = this;

        boolean packageRequired = renameFilterModel1.memberAccessFlags.isPackageRequired();
        return flowControlKey == 0 ? packageRequired : packageRequired;
    }

    public void setMemberPackagePrivate(Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.requirePackage();
        this.setChanged();
        this.notifyObservers();
    }

    public void setClassAbstract(boolean abstractRequired) throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.setAbstractRequired(abstractRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberVolatile(boolean volatileRequired) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(2);
        }

        this.memberAccessFlags.setVolatileRequired(volatileRequired);
        this.setChanged();
        this.notifyObservers();
    }

    public String getClassName() {
        return this.className;
    }

    public void setClassName(String text) throws ZKMException, IOException {
        boolean flag = !this.className.equals(text);
        this.className = text;
        if (flag) {
            this.setChanged();
            this.notifyObservers();
        }
    }

    public boolean isClassPackagePrivate() {
        int flowControlKey = ZKMScriptSimpleNode.getFlowControlKey();
        RenameFilterModel renameFilterModel1 = this;
        if (this.classAccessFlags == null) {
            return false;
        }

        renameFilterModel1 = this;

        boolean packageRequired = renameFilterModel1.classAccessFlags.isPackageRequired();
        return flowControlKey == 0 ? packageRequired : packageRequired;
    }

    public void setMemberPublic(Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.requirePublic();
        this.setChanged();
        this.notifyObservers();
    }

    public AccessFlagsSpec getMemberAccessFlags() {
        return this.memberAccessFlags;
    }

    public String getClassAccessText() {
        StringBuffer stringBuffer = new StringBuffer();
        if (this.isClassPackagePrivate()) {
            stringBuffer.append("package ");
        }

        stringBuffer.append(this.classAccessFlags != null ? this.classAccessFlags.toSpecString() : "");
        return stringBuffer.toString();
    }

    public String getInterfaceNamesText() {
        if (this.interfaceNames != null && this.interfaceNames.size() > 0) {
            StringBuffer stringBuffer = new StringBuffer();
            int index = 0;
            int index2 = 0;

            for (List list1 = this.interfaceNames; index2 < list1.size(); list1 = this.interfaceNames) {
                stringBuffer.append((String) this.interfaceNames.get(index));
                if (index < this.interfaceNames.size() - 1) {
                    stringBuffer.append(", ");
                }

                index2 = ++index;
            }

            return stringBuffer.toString();
        }
        return "";
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public void setFieldName(String text) throws ZKMException, IOException {
        this.fieldName = text;
        this.setChanged();
        this.notifyObservers();
    }

    public void setClassPackagePrivate() throws ZKMException, IOException {
        if (this.classAccessFlags == null) {
            this.classAccessFlags = new AccessFlagsSpec(1);
        }

        this.classAccessFlags.requirePackage();
        this.setChanged();
        this.notifyObservers();
    }

    public void setMemberNotStatic(boolean staticForbidden, Integer integer) throws ZKMException, IOException {
        if (this.memberAccessFlags == null) {
            this.memberAccessFlags = new AccessFlagsSpec(integer);
        }

        this.memberAccessFlags.setStaticForbidden(staticForbidden);
        this.setChanged();
        this.notifyObservers();
    }

    public int getParameterKind() {
        return this.parameterKind;
    }

    public boolean isLinkedMethod() {
        return this.parameterKind == 4 && this.linkedMethodName != null;
    }

    public AccessFlagsSpec getClassAccessFlags() {
        return this.classAccessFlags;
    }

    public boolean hasLinkPrefix() {
        return this.className.indexOf("<link>") > 0;
    }
}
