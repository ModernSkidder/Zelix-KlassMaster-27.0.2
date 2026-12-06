package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.classfile.hierarchy.ClasspathClassResolver;
import com.zelix.klassmaster.config.HiddenOptionFlags;

public abstract class TranslatedStackTrace {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public StackTraceLine[] lines;

    private static void staticInit() {}

    public boolean hasMappedClasses() {
        int index = 0;
        int index2 = 0;

        for (StackTraceLine[] stackTraceLines = this.lines; index2 < stackTraceLines.length; stackTraceLines = this.lines) {
            if (this.lines[index].isClassMapped()) {
                return true;
            }

            index2 = ++index;
        }

        return false;
    }

    public String format(int value, LoadedChangeLog loadedChangeLog, ClasspathClassResolver classpathClassResolver) {
        StringBuffer stringBuffer = new StringBuffer(1024);
        boolean callTraceBreak = false;
        StackTraceLine stackTraceLine1 = null;

        for (int i = this.lines.length - 1; i >= 0; i += -1) {
            StackTraceLine stackTraceLine2 = this.lines[i];
            if (callTraceBreak) {
                if (stackTraceLine2.isValidFrame()) {
                    String className = stackTraceLine2.getClassName();
                    if (className.startsWith("java.") || className.startsWith("sun.")) {
                        stringBuffer.append("<Break in method call trace.>" + HiddenOptionFlags.LINE_SEPARATOR);
                    } else if (stackTraceLine1.isStaticInitializer()) {
                        stringBuffer.append("<Break in method call trace due to class initializer call.>" + HiddenOptionFlags.LINE_SEPARATOR);
                    } else {
                        stringBuffer.append("<Break in method call trace. Could be due to JIT compiler inlining of method.>" + HiddenOptionFlags.LINE_SEPARATOR);
                    }
                } else {
                    stringBuffer.append("<Break in method call trace.>" + HiddenOptionFlags.LINE_SEPARATOR);
                }
            }

            stringBuffer.append(stackTraceLine2.formatLine(value, loadedChangeLog, classpathClassResolver));
            if (stackTraceLine2.hasError()) {
                stringBuffer.append("<" + stackTraceLine2.getErrorMessage() + ">" + HiddenOptionFlags.LINE_SEPARATOR);
            }

            callTraceBreak = stackTraceLine2.hasCallTraceBreak();
            stackTraceLine1 = stackTraceLine2;
        }

        return stringBuffer.toString();
    }
}
