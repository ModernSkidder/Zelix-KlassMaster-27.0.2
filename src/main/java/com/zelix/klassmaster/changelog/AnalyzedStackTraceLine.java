package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.MethodInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

public class AnalyzedStackTraceLine extends StackTraceLine {
    public AnalyzedStackTraceLine(HashSet hashSet, LoadedChangeLog loadedChangeLog) throws StackTraceTranslateException {
        boolean flag = true;
        ArrayList arrayList = null;

        for (Iterator iterator = hashSet.iterator(); iterator.hasNext(); flag = false) {
            FrameMethodCandidate frameMethodCandidate = (FrameMethodCandidate) iterator.next();
            if (flag) {
                ResolvedStackTraceLine resolvedStackTraceLine = frameMethodCandidate.getStackTraceLine();
                super.frameLine = resolvedStackTraceLine.getFrameLine();
                super.callTraceBreak = frameMethodCandidate.hasCallTraceBreak();
                if (!super.frameLine.isValidFrame()) {
                    break;
                }

                arrayList = new ArrayList(hashSet.size());
                MethodInfo methodInfo1 = frameMethodCandidate.getMethod();
                this.resolveClassAndLine(resolvedStackTraceLine, loadedChangeLog);
                MethodNameAndArgs[] methodNameAndArgs = this.resolveOriginalMethodNames(methodInfo1, loadedChangeLog);

                for (int i = 0; i < methodNameAndArgs.length; i++) {
                    arrayList.add(methodNameAndArgs[i]);
                }
            } else {
                MethodInfo methodInfo2 = frameMethodCandidate.getMethod();
                MethodNameAndArgs[] methodNameAndArgs1 = this.resolveOriginalMethodNames(methodInfo2, loadedChangeLog);

                for (int i = 0; i < methodNameAndArgs1.length; i++) {
                    arrayList.add(methodNameAndArgs1[i]);
                }
            }
        }

        int index = 0;
        if (arrayList != null) {
            super.methodCandidates = new MethodNameAndArgs[arrayList.size()];
            Iterator iterator1 = arrayList.iterator();

            while (iterator1.hasNext()) {
                super.methodCandidates[index++] = (MethodNameAndArgs) iterator1.next();
            }
        }
    }

    public MethodNameAndArgs[] resolveOriginalMethodNames(MethodInfo methodInfo1,
            LoadedChangeLog loadedChangeLog) throws StackTraceTranslateException {
        StringBuilder stringBuilder = new StringBuilder();
        List list1 = methodInfo1.getParameterTypeNames();
        String[] strings = this.translateArgumentTypes(list1, stringBuilder, loadedChangeLog);
        String returnTypeName = methodInfo1.getReturnTypeName();
        String text = this.translateTypeName(returnTypeName, loadedChangeLog);
        MethodNameAndArgs[] methodNameAndArgs;
        if (methodInfo1.isConstructor()) {
            int value = super.className.lastIndexOf(".");
            String text2;
            if (value == -1) {
                text2 = super.className;
            } else {
                text2 = super.className.substring(value + 1);
            }

            methodNameAndArgs = new MethodNameAndArgs[]{new MethodNameAndArgs(text2, strings)};
        } else if (methodInfo1.isStaticInitializer()) {
            methodNameAndArgs = new MethodNameAndArgs[]{new MethodNameAndArgs("static", strings)};
        } else {
            String jvmName = methodInfo1.getJvmName();
            String[] strings1 = loadedChangeLog.findOriginalMethodNames(super.className, jvmName, text, stringBuilder.toString());
            if (strings1 != null && strings1.length != 0) {
                methodNameAndArgs = new MethodNameAndArgs[strings1.length];

                for (int i = 0; i < strings1.length; i++) {
                    methodNameAndArgs[i] = new MethodNameAndArgs(strings1[i], strings);
                }
            } else {
                if (loadedChangeLog.isNewClassName(super.className)) {
                    StringBuilder stringBuilder1 = new StringBuilder();

                    for (int i = 0; i < list1.size(); i++) {
                        stringBuilder1.append((String) list1.get(i));
                        if (i < list1.size() - 1) {
                            stringBuilder1.append(", ");
                        }
                    }

                    throw new StackTraceTranslateException(
                            "Method '"
                                    + returnTypeName
                                    + " "
                                    + jvmName
                                    + "("
                                    + stringBuilder1.toString()
                                    + ")' is in the bytecode of class with original name '"
                                    + super.className
                                    + "' but doesn't appear in the change log. Change log does not correspond to obfuscated bytecode."
                    );
                }

                methodNameAndArgs = new MethodNameAndArgs[]{new MethodNameAndArgs(jvmName, strings)};
            }
        }

        return methodNameAndArgs;
    }
}
