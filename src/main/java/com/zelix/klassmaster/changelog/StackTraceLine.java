package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.AbstractMethodInfo;
import com.zelix.klassmaster.classfile.FieldNameTypeSignature;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClasspathClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ClassLookupException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public abstract class StackTraceLine {
    public static final String[] EMPTY_STRING_ARRAY = new String[0];
    public static String indent;

    static {
        Integer integer = 32;
        indent = ZKMStringUtils.repeatChar(4, integer);
    }

    public String className;
    public MethodNameAndArgs[] methodCandidates;
    public boolean callTraceBreak;
    public String sourceFileName;
    public boolean classMapped;
    public boolean translated;
    public StackTraceFrameLine frameLine;
    public Integer lineNumber;

    public String getClassName() {
        return this.className;
    }

    public void appendSourceLocation(StringBuffer stringBuffer) {
        if (this.sourceFileName != null && this.sourceFileName.length() > 0) {
            stringBuffer.append("(" + this.sourceFileName);
            if (this.lineNumber != null) {
                stringBuffer.append(":" + this.lineNumber);
            }

            stringBuffer.append(")");
        }
    }

    public boolean isStaticInitializer() {
        return this.methodCandidates != null && this.methodCandidates.length == 1 && this.methodCandidates[0].getMethodName().equals("static");
    }

    public String getErrorMessage() {
        return this.frameLine.getErrorMessage();
    }

    public boolean hasError() {
        return this.frameLine.hasError();
    }

    public String translateTypeName(String text, LoadedChangeLog loadedChangeLog) {
        String text2 = text;
        int value = text2.indexOf("[");
        String text3;
        if (value != -1) {
            text3 = text2.substring(value);
            text2 = text2.substring(0, value);
        } else {
            text3 = "";
        }

        String newClassName = loadedChangeLog.getNewClassName(text2);
        if (newClassName == null) {
            newClassName = text2;
        }

        return newClassName + text3;
    }

    public boolean isValidFrame() {
        return this.frameLine.isValidFrame();
    }

    public String[] translateArgumentTypes(List list1, StringBuilder stringBuilder, LoadedChangeLog loadedChangeLog) {
        int count = list1.size();
        String[] strings = new String[count];

        for (int i = 0; i < count; i++) {
            String text = (String) list1.get(i);
            strings[i] = this.translateTypeName(text, loadedChangeLog);
            stringBuilder.append(strings[i]);
            if (i < count - 1) {
                stringBuilder.append(", ");
            }
        }

        return strings;
    }

    public void translateFreeText(StringBuffer stringBuffer, String text, LoadedChangeLog loadedChangeLog) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, "@: ()\",", true);
        ArrayList arrayList = new ArrayList(stringTokenizer.countTokens());

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            arrayList.add(text2);
        }

        for (int i = 0; i < arrayList.size(); i++) {
            String text3 = (String) arrayList.get(i);
            switch (text3) {
                case "@":
                case ":":
                case " ":
                case ")":
                case ",":
                case "\"":
                case "(":
                    stringBuffer.append(text3);
                    break;
                default:
                    boolean flag = text3.indexOf("/") > -1;
                    int index = 0;
                    String text4;
                    if (flag) {
                        text4 = text3.replace('/', '.');
                    } else {
                        text4 = text3;
                    }

                    if (text4.startsWith("[") && text4.endsWith(";")) {
                        while (text4.charAt(index) == '[') {
                            index++;
                        }

                        if (text4.charAt(index) == 'L') {
                            text4 = text4.substring(index + 1, text4.length() - 1);
                        }
                    }

                    if (text4.indexOf(46) > 0 && text4.indexOf(46) < text4.length() - 1) {
                        boolean flag2 = false;
                        int index2 = text4.lastIndexOf(".");
                        if (arrayList.size() > i + 1
                                && ((String) arrayList.get(i + 1)).equals("(")
                                && arrayList.indexOf(")") > i + 1
                                && ZKMStringUtils.countChar(text4, '.') > 1
                                && index2 < text4.length() - 1) {
                            String text5 = text4.substring(0, index2);
                            String newClassName = loadedChangeLog.getNewClassName(text5);
                            if (newClassName != null) {
                                String text6 = text4.substring(index2 + 1);
                                StringBuilder stringBuilder = new StringBuilder();
                                int bc = i + 2;
                                int bf = bc;

                                for (int j = arrayList.indexOf(")"); bf < j; j = arrayList.indexOf(")")) {
                                    String text7 = (String) arrayList.get(bc);
                                    String text8 = loadedChangeLog.toNewTypeName(text7);
                                    stringBuilder.append(text8);
                                    bf = ++bc;
                                }

                                String text9 = stringBuilder.toString();
                                String[] strings = loadedChangeLog.findOriginalMethodNames(newClassName, text6, (String) null, text9);
                                String text10;
                                if (strings != null && strings.length > 0) {
                                    text10 = "." + strings[0];
                                } else {
                                    text10 = text4.substring(index2);
                                }

                                if (flag) {
                                    newClassName = newClassName.replace('.', '/');
                                }

                                stringBuffer.append(newClassName);
                                stringBuffer.append(text10);
                                flag2 = true;
                            }
                        }

                        if (!flag2) {
                            if (arrayList.size() > i + 1 && ((String) arrayList.get(i + 1)).equals("(")) {
                                stringBuffer.append(text3);
                            } else {
                                String newClassName2 = loadedChangeLog.getNewClassName(text4);
                                if (newClassName2 != null) {
                                    if (flag) {
                                        newClassName2 = newClassName2.replace('.', '/');
                                    }

                                    stringBuffer.append(newClassName2);
                                    if (index > 0) {
                                        for (int j = 0; j < index; j++) {
                                            stringBuffer.append("[]");
                                        }
                                    }
                                } else {
                                    stringBuffer.append(text3);
                                }
                            }
                        }
                    } else {
                        stringBuffer.append(text3);
                    }
            }
        }
    }

    public final boolean resolveClassAndLine(StackTraceLineInfo stackTraceLineInfo,
            LoadedChangeLog loadedChangeLog) throws StackTraceTranslateException {
        String className2 = stackTraceLineInfo.getClassName();
        String newClassName = loadedChangeLog.getNewClassName(className2);
        if (newClassName != null) {
            this.classMapped = true;
            this.className = newClassName;
            String sourceName = loadedChangeLog.getSourceName(newClassName);
            if (sourceName != null) {
                this.sourceFileName = sourceName;
            }

            if (stackTraceLineInfo.hasLineNumber()) {
                Long long1 = 121982683753216L;
                int lineNumber2 = stackTraceLineInfo.getLineNumber(0, long1);
                if (lineNumber2 < 0) {
                    throw new StackTraceTranslateException("Line number \"" + lineNumber2 + "\" is negative in '" + stackTraceLineInfo.getLineText() + "'.");
                }

                if (loadedChangeLog.hasLineNumberMappings(newClassName)) {
                    Integer integer = loadedChangeLog.lookupLineNumber(newClassName, lineNumber2);
                    if (integer == null) {
                        throw new StackTraceTranslateException(
                                "Line number '"
                                        + lineNumber2
                                        + "' in '"
                                        + stackTraceLineInfo.getLineText()
                                        + "' could not be matched. Change log does not correspond to obfuscated bytecode."
                        );
                    }

                    this.lineNumber = integer;
                    this.translated = true;
                } else {
                    this.lineNumber = lineNumber2;
                    this.translated = true;
                }
            } else {
                this.translated = true;
            }

            return true;
        }
        this.className = className2;
        this.classMapped = false;
        this.translated = false;
        return false;
    }

    public final String formatLine(int value, LoadedChangeLog loadedChangeLog,
            ClasspathClassResolver classpathClassResolver) {
        if (this.methodCandidates != null) {
            Arrays.sort(this.methodCandidates);
        }

        StringBuffer stringBuffer = new StringBuffer(64);
        if (this.frameLine.isValidFrame() && this.classMapped) {
            stringBuffer.append(indent + "at " + this.className);
            if (this.methodCandidates != null && this.methodCandidates.length != 0) {
                if (this.methodCandidates.length == 1) {
                    stringBuffer.append("." + this.methodCandidates[0].getMethodName());
                    this.appendArguments(this.methodCandidates[0], value, stringBuffer);
                    this.appendSourceLocation(stringBuffer);
                } else {
                    int bc = stringBuffer.length() + 1;
                    Integer integer = 32;
                    String text = ZKMStringUtils.repeatChar(bc, integer);
                    int index = 0;
                    bc = 0;

                    for (MethodNameAndArgs[] methodNameAndArgs = this.methodCandidates; bc < methodNameAndArgs.length; methodNameAndArgs = this.methodCandidates) {
                        if (index == 0) {
                            stringBuffer.append(".");
                        } else {
                            stringBuffer.append(text);
                        }

                        stringBuffer.append(this.methodCandidates[index].getMethodName());
                        this.appendArguments(this.methodCandidates[index], value, stringBuffer);
                        if (index == 0) {
                            this.appendSourceLocation(stringBuffer);
                            stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR);
                        } else if (index < this.methodCandidates.length - 1) {
                            stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR);
                        }

                        bc = ++index;
                    }
                }
            }

            stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR);
        } else {
            label90:
            {
                String lineText = this.frameLine.getLineText();
                StringBuffer stringBuffer1;
                String text2;
                if (!this.frameLine.hasError()) {
                    if (!this.frameLine.isValidFrame() || this.classMapped) {
                        if (loadedChangeLog != null) {
                            if (lineText.indexOf("Exception in ") > -1
                                    && lineText.indexOf("java.lang.NullPointerException") > -1
                                    && lineText.indexOf("Cannot invoke \"") > -1) {
                                this.translateNullPointerMessage(stringBuffer, lineText, loadedChangeLog, classpathClassResolver);
                                break label90;
                            }

                            this.translateFreeText(stringBuffer, lineText, loadedChangeLog);
                            break label90;
                        }

                        stringBuffer.append(lineText);
                        break label90;
                    }

                    stringBuffer1 = stringBuffer;
                    text2 = indent;
                } else {
                    stringBuffer1 = stringBuffer;
                    text2 = indent;
                }

                stringBuffer1.append(text2);
                stringBuffer.append(lineText);
            }

            stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR);
        }

        return stringBuffer.toString();
    }

    public boolean isClassMapped() {
        return this.classMapped;
    }

    public AbstractMethodInfo[] findMethodsInHierarchy(ProgramClass programClass1,
            FieldNameTypeSignature fieldNameTypeSignature,
            ClasspathClassResolver classpathClassResolver) throws ZKMException, IOException {
        AbstractMethodInfo[] abstractMethodInfos = programClass1.findMethodsByNameAndType(fieldNameTypeSignature);
        if (abstractMethodInfos != null && abstractMethodInfos.length > 0) {
            return abstractMethodInfos;
        }

        String superclassName = programClass1.getSuperclassName();
        if (!superclassName.equals("java/lang/Object")) {
            ProgramClass programClass2 = classpathClassResolver.loadProgramClass(superclassName);
            abstractMethodInfos = this.findMethodsInHierarchy(programClass2, fieldNameTypeSignature, classpathClassResolver);
            if (abstractMethodInfos != null && abstractMethodInfos.length > 0) {
                return abstractMethodInfos;
            }
        }

        String[] strings = programClass1.getInterfaceNames();

        for (String text : strings) {
            ProgramClass programClass3 = classpathClassResolver.loadProgramClass(text);
            abstractMethodInfos = this.findMethodsInHierarchy(programClass3, fieldNameTypeSignature, classpathClassResolver);
            if (abstractMethodInfos != null && abstractMethodInfos.length > 0) {
                return abstractMethodInfos;
            }
        }

        return null;
    }

    public boolean hasCallTraceBreak() {
        return this.callTraceBreak;
    }

    public void appendArguments(MethodNameAndArgs methodNameAndArgs, int value, StringBuffer stringBuffer) {
        String[] strings = methodNameAndArgs.getArgumentTypes();
        if (value != 1 && strings != null) {
            if (value == 2 || value == 3) {
                stringBuffer.append("(");

                for (int i = 0; i < strings.length; i++) {
                    if (value == 3) {
                        stringBuffer.append(strings[i]);
                    } else if (value == 2) {
                        String text = strings[i];
                        int bc = text.lastIndexOf(".");
                        if (bc > -1) {
                            text = text.substring(bc + 1);
                        }

                        stringBuffer.append(text);
                    }

                    if (i < strings.length - 1) {
                        stringBuffer.append(", ");
                    }
                }

                stringBuffer.append(")");
            }
        }
    }

    public AbstractMethodInfo[] findMethods(ProgramClass programClass1, String text, String text2,
            ClasspathClassResolver classpathClassResolver) throws ZKMException, IOException {
        FieldNameTypeSignature fieldNameTypeSignature = new FieldNameTypeSignature(text, MethodSignature.parseParameterList(text2));
        AbstractMethodInfo[] abstractMethodInfos = programClass1.findMethodsByNameAndType(fieldNameTypeSignature);
        return abstractMethodInfos != null && abstractMethodInfos.length > 0
                ? abstractMethodInfos
                : this.findMethodsInHierarchy(programClass1, fieldNameTypeSignature, classpathClassResolver);
    }

    public void translateNullPointerMessage(StringBuffer stringBuffer, String text, LoadedChangeLog loadedChangeLog,
            ClasspathClassResolver classpathClassResolver) {
        String text2 = null;
        boolean flag = false;

        try {
            int index = text.indexOf("Cannot invoke \"");
            if (index > 0) {
                int index2 = text.indexOf("\"", index + "Cannot invoke \"".length());
                if (index2 > -1) {
                    text2 = text.substring(index + "Cannot invoke \"".length(), index2);
                    int bc = text2.indexOf(40);
                    if (bc > 1) {
                        int bd = text2.indexOf(41);
                        if (bd == text2.length() - 1) {
                            String text3 = text2.substring(0, bc);
                            int be = text3.lastIndexOf(".");
                            if (be > 0 && be < text3.length() - 1) {
                                String text4 = text3.substring(0, be);
                                String text5 = text3.substring(be + 1);
                                String text6 = text2.substring(bc + 1, bd);
                                StringBuilder stringBuilder = new StringBuilder();
                                StringTokenizer stringTokenizer = new StringTokenizer(text6, " ,");

                                while (stringTokenizer.hasMoreTokens()) {
                                    String text7 = loadedChangeLog.toNewTypeName(stringTokenizer.nextToken());
                                    stringBuilder.append(text7);
                                    if (stringTokenizer.hasMoreTokens()) {
                                        stringBuilder.append(", ");
                                    }
                                }

                                String newClassName = loadedChangeLog.getNewClassName(text4);
                                if (newClassName == null) {
                                    newClassName = text4;
                                }

                                if (classpathClassResolver != null) {
                                    ProgramClass programClass1 = null;

                                    try {
                                        programClass1 = classpathClassResolver.loadProgramClass(ZKMUtils.dotsToSlashes(text4));
                                    } catch (ClassLookupException classLookupException) {}

                                    if (programClass1 != null) {
                                        AbstractMethodInfo[] abstractMethodInfos = this.findMethods(programClass1, text5, text6, classpathClassResolver);
                                        if (abstractMethodInfos != null && abstractMethodInfos.length == 1) {
                                            AbstractMethodInfo abstractMethodInfo = abstractMethodInfos[0];
                                            if (abstractMethodInfo.isProgramMember()) {
                                                String newClassName2 = loadedChangeLog.getNewClassName(abstractMethodInfo.getDottedClassName());
                                                String text8 = stringBuilder.toString();
                                                String[] strings = loadedChangeLog.findOriginalMethodNames(newClassName2, text5, (String) null, text8);
                                                stringBuffer.append(text.substring(0, index + "Cannot invoke \"".length()));
                                                stringBuffer.append(newClassName);
                                                stringBuffer.append(".");
                                                stringBuffer.append(strings[0]);
                                                stringBuffer.append('(');
                                                stringBuffer.append(stringBuilder);
                                                stringBuffer.append(')');
                                                this.translateFreeText(stringBuffer, text.substring(index2), loadedChangeLog);
                                                flag = true;
                                            }
                                        }
                                    }
                                } else {
                                    String text9 = stringBuilder.toString();
                                    String[] strings1 = loadedChangeLog.findOriginalMethodNames(newClassName, text5, (String) null, text9);
                                    if (strings1 != null && strings1.length == 1) {
                                        stringBuffer.append(text.substring(0, index + "Cannot invoke \"".length()));
                                        stringBuffer.append(newClassName);
                                        stringBuffer.append(".");
                                        stringBuffer.append(strings1[0]);
                                        stringBuffer.append('(');
                                        stringBuffer.append(stringBuilder);
                                        stringBuffer.append(')');
                                        this.translateFreeText(stringBuffer, text.substring(index2), loadedChangeLog);
                                        flag = true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception exception) {}

        if (text2 == null || !flag) {
            this.translateFreeText(stringBuffer, text, loadedChangeLog);
        }
    }
}
