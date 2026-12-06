package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.constpool.ConstantPoolEntry;
import com.zelix.klassmaster.util.ObjectPair;

import java.util.List;
import java.util.StringTokenizer;

public class ParsedLineStackFrame extends StackTraceLine {
    public ParsedLineStackFrame(StackTraceFrameLine stackTraceFrameLine,
            LoadedChangeLog loadedChangeLog) throws StackTraceTranslateException {
        super.frameLine = stackTraceFrameLine;
        if (stackTraceFrameLine.isValidFrame()) {
            this.resolveClassAndLine(stackTraceFrameLine, loadedChangeLog);
            if (super.translated) {
                String methodName = stackTraceFrameLine.getMethodName();
                String methodDescriptor = stackTraceFrameLine.getMethodDescriptor();
                if (methodDescriptor != null) {
                    List list1 = ConstantPoolEntry.getParameterJavaTypes(methodDescriptor);
                    StringBuilder stringBuilder = new StringBuilder();
                    String[] strings = this.translateArgumentTypes(list1, stringBuilder, loadedChangeLog);
                    String text = ConstantPoolEntry.descriptorToJavaType(methodDescriptor);
                    String text2 = null;
                    if (text != null && text.length() > 0) {
                        text2 = this.translateTypeName(text, loadedChangeLog);
                    }

                    if (methodName.equals("<init>")) {
                        int value = super.className.lastIndexOf(".");
                        String text3;
                        if (value == -1) {
                            text3 = super.className;
                        } else {
                            text3 = super.className.substring(value + 1);
                        }

                        super.methodCandidates = new MethodNameAndArgs[1];
                        super.methodCandidates[0] = new MethodNameAndArgs(text3, strings);
                    } else if (methodName.equals("<clinit>")) {
                        String text4 = "static";
                        super.methodCandidates = new MethodNameAndArgs[1];
                        super.methodCandidates[0] = new MethodNameAndArgs(text4, strings);
                    } else {
                        String[] strings2 = loadedChangeLog.findOriginalMethodNames(super.className, methodName, text2, stringBuilder.toString());
                        if (strings2 != null && strings2.length != 0) {
                            super.methodCandidates = new MethodNameAndArgs[strings2.length];

                            for (int i = 0; i < strings2.length; i++) {
                                super.methodCandidates[i] = new MethodNameAndArgs(strings2[i], strings);
                            }
                        } else {
                            String text5 = methodName;
                            super.methodCandidates = new MethodNameAndArgs[1];
                            super.methodCandidates[0] = new MethodNameAndArgs(text5, strings);
                        }
                    }
                } else if (methodName.equals("<init>")) {
                    super.methodCandidates = new MethodNameAndArgs[1];
                    int bc = super.className.lastIndexOf(".");
                    String text6;
                    if (bc == -1) {
                        text6 = super.className;
                    } else {
                        text6 = super.className.substring(bc + 1);
                    }

                    super.methodCandidates[0] = new MethodNameAndArgs(text6, null);
                } else if (methodName.equals("<clinit>")) {
                    super.methodCandidates = new MethodNameAndArgs[1];
                    String text7 = "static";
                    super.methodCandidates[0] = new MethodNameAndArgs(text7, StackTraceLine.EMPTY_STRING_ARRAY);
                } else {
                    List list2 = loadedChangeLog.findOriginalMethods(super.className, methodName);
                    if (list2 != null) {
                        super.methodCandidates = new MethodNameAndArgs[list2.size()];

                        for (int i = 0; i < list2.size(); i++) {
                            ObjectPair objectPair = (ObjectPair) list2.get(i);
                            String[] strings1 = StackTraceLine.EMPTY_STRING_ARRAY;
                            String text8 = (String) objectPair.getSecond();
                            MethodNameAndArgs[] methodNameAndArgs;
                            if (text8 == null) {
                                methodNameAndArgs = super.methodCandidates;
                            } else {
                                StringTokenizer stringTokenizer = new StringTokenizer(text8, ", ");
                                strings1 = new String[stringTokenizer.countTokens()];
                                int be = 0;

                                while (stringTokenizer.hasMoreTokens()) {
                                    strings1[be++] = stringTokenizer.nextToken();
                                }

                                methodNameAndArgs = super.methodCandidates;
                            }

                            methodNameAndArgs[i] = new MethodNameAndArgs((String) objectPair.getFirst(), strings1);
                        }
                    } else {
                        super.methodCandidates = new MethodNameAndArgs[1];
                        String methodDescriptor2 = stackTraceFrameLine.getMethodDescriptor();
                        if (methodDescriptor2 != null) {
                            List list3 = ConstantPoolEntry.getParameterJavaTypes(methodDescriptor2);
                            super.methodCandidates[0] = new MethodNameAndArgs(methodName, ((java.lang.String[]) (list3.toArray(new String[list3.size()]))));
                        } else {
                            super.methodCandidates[0] = new MethodNameAndArgs(methodName, null);
                        }
                    }
                }
            }
        }
    }
}
