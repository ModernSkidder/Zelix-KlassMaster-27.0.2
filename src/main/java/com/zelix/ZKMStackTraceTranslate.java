package com.zelix;

import com.zelix.klassmaster.archive.TempFileManager;
import com.zelix.klassmaster.changelog.StackTraceTranslator;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.engine.JvmVersionMessages;
import com.zelix.klassmaster.engine.ZKMApiBase;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.JavaRuntimeVersion;
import com.zelix.klassmaster.util.ZKMAssert;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Set;
import java.util.StringTokenizer;

public class ZKMStackTraceTranslate extends JvmVersionMessages {
    public static final int NO_PARAM_TYPES = 1;
    public static final int FULL_PARAM_TYPES = 3;
    public static final int UNQUALIFIED_PARAM_TYPES = 2;
    public ArrayList changeLogFileNames;
    public Set classpathErrorPaths;
    public StackTraceTranslator translator;

    public ZKMStackTraceTranslate(String[] strings) {
        this(strings, null);
    }

    public ZKMStackTraceTranslate(String text) {
        this(text, null);
    }

    public ZKMStackTraceTranslate(String[] strings, String text) {
        this.mandatoryContruction(strings, null);
    }

    public ZKMStackTraceTranslate(String text, String text2) {
        if (text == null) {
            throw new IllegalArgumentException("Change log file name must not be null");
        }

        String[] strings = new String[]{text};
        this.mandatoryContruction(strings, null);
    }

    public static void launchTranslator() {
        if (HiddenOptionFlags.TEST_JVM_VERSION && JavaRuntimeVersion.getRuntimeClassMajorVersion() < 52) {
            System.err.println(JvmVersionMessages.LINE_SEPARATOR + JvmVersionMessages.JVM_VERSION_ERROR + JvmVersionMessages.LINE_SEPARATOR);
            System.exit(1);
        }

        try {
            ZKMApiBase.showStackTraceTranslate();
        } catch (IllegalAccessException illegalAccessException) {
            System.err
                    .println(
                            JvmVersionMessages.LINE_SEPARATOR
                                    + "Unexpected Error [B]. Please report the problem to "
                                    + "bugs2@zelix.com"
                                    + JvmVersionMessages.LINE_SEPARATOR
                    );
        } catch (NoClassDefFoundError noClassDefFoundError) {
            String property = System.getProperty("java.class.path");
            if (property != null) {
                if (property.indexOf("ZKMTranslate.jar") == -1) {
                    System.err.println("Startup Error. (Check that ZKMTranslate.jar is in classpath) (1)");
                } else if (isTranslateJarOnClasspath(property)) {
                    System.err
                            .println(
                                    JvmVersionMessages.LINE_SEPARATOR
                                            + "Unexpected Error [C]. Please report the problem to "
                                            + "bugs2@zelix.com"
                                            + JvmVersionMessages.LINE_SEPARATOR
                            );
                } else {
                    System.err.println("Startup Error. (ZKMTranslate.jar not found where specified by classpath)");
                }
            } else {
                System.err.println("Startup Error. (Check that ZKMTranslate.jar is in classpath) (2)");
            }

            System.err.println("Classpath is: \"" + property + "\"");
        } catch (InvocationTargetException invocationTargetException) {
            Throwable throwable = invocationTargetException.getTargetException();
            System.err
                    .println(
                            JvmVersionMessages.LINE_SEPARATOR
                                    + "Unexpected Error [D]. Please report the problem to "
                                    + "bugs2@zelix.com"
                                    + JvmVersionMessages.LINE_SEPARATOR
                    );
            throwable.printStackTrace(System.err);
        } catch (NoSuchMethodException noSuchMethodException) {
            System.err
                    .println(
                            JvmVersionMessages.LINE_SEPARATOR
                                    + "Unexpected Error [E]. Please report the problem to "
                                    + "bugs2@zelix.com"
                                    + JvmVersionMessages.LINE_SEPARATOR
                    );
        } catch (Throwable throwable1) {
            System.err
                    .println(
                            JvmVersionMessages.LINE_SEPARATOR
                                    + "Unexpected Error [G]. Please report the problem to "
                                    + "bugs2@zelix.com"
                                    + JvmVersionMessages.LINE_SEPARATOR
                    );
            throwable1.printStackTrace(System.err);
        }
    }

    public static boolean isTranslateJarOnClasspath(String text) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, JvmVersionMessages.PATH_SEPARATOR);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            if (text2.endsWith("ZKMTranslate.jar") && new File(text2).exists()) {
                return true;
            }
        }

        return false;
    }

    public static void main(String[] strings) {
        TempFileManager.deleteStaleTempFiles();
        launchTranslator();
    }

    public String getTranslatedStackTrace(String text, boolean flag) {
        return this.getTranslatedStackTrace(text, flag, 2);
    }

    public String getOldClassName(String text) {
        try {
            String text2;
            try {
                text2 = this.translator.translateClassName(text);
            } catch (ZKMException zkmException) {
                text2 = "ZKM ERROR (2): \"" + zkmException.getMessage() + "\"" + JvmVersionMessages.LINE_SEPARATOR;
            }

            return text2;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getTranslatedStackTrace(String text, boolean flag, int value) {
        try {
            String text2;
            try {
                text2 = this.translator.translate(text, flag, value);
            } catch (ZKMException zkmException) {
                String text3 = null;
                if (this.classpathErrorPaths != null && this.classpathErrorPaths.size() > 0) {
                    text3 = ZKMUtils.toQuotedListString(ZKMUtils.describeTempFileNames(this.classpathErrorPaths));
                }

                text2 = "ZKM ERROR (1): \""
                        + zkmException.getMessage()
                        + "\""
                        + JvmVersionMessages.LINE_SEPARATOR
                        + (text3 != null ? "Initial classpath paths in error : " + text3 + ZKMAssert.lineSeparator : "");
            }

            return text2;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldMethodName(String text, String text2) {
        try {
            try {
                text2 = text2.trim();
                int index = text2.indexOf(" ");
                if (index <= -1) {
                    return "'" + text2 + "' is not a valid method signature (3)";
                }

                String text3 = text2.substring(0, index);
                String text4 = text2.substring(index + 1);
                text4 = text4.trim();
                int index2 = text4.indexOf("(");
                if (index2 <= 0) {
                    return "'" + text2 + "' is not a valid method signature (2)";
                }

                String text5 = text4.substring(0, index2);
                int bc = text4.indexOf(")", index2);
                if (bc <= -1) {
                    return "'" + text2 + "' is not a valid method signature (1)";
                }

                String text6 = text4.substring(index2 + 1, bc);
                ArrayList arrayList = new ArrayList();
                StringTokenizer stringTokenizer = new StringTokenizer(text6, ",");

                while (stringTokenizer.hasMoreTokens()) {
                    arrayList.add(stringTokenizer.nextToken().trim());
                }

                String[] strings = new String[arrayList.size()];
                strings = ((java.lang.String[]) (arrayList.toArray(strings)));
                return this.translator.getOriginalMethodName(text, text5, strings, text3);
            } catch (ZKMException zkmException) {
                return "ZKM ERROR (5): \"" + zkmException.getMessage() + "\"" + JvmVersionMessages.LINE_SEPARATOR;
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void close() {
        if (this.translator != null) {
            this.translator.dispose();
        }

        TempFileManager.deleteStaleTempFiles();
    }

    public void mandatoryContruction(String[] strings, String text) {
        ZKMApiBase.isZkmJarInClasspath(null);
        this.changeLogFileNames = new ArrayList(strings.length);
        int index = 0;

        for (String text2 : strings) {
            if (text2 == null) {
                throw new IllegalArgumentException("Change log file name " + index + " must not be null");
            }

            this.changeLogFileNames.add(text2);
            index++;
        }

        Object zkmClasspath = null;
        this.translator = new StackTraceTranslator(this.changeLogFileNames, (ZKMClasspath) zkmClasspath);
    }

    public String getOldMethodName(String text, String text2, String[] strings, String text3) {
        try {
            try {
                return this.translator.getOriginalMethodName(text, text2, strings, text3);
            } catch (ZKMException zkmException) {
                return "ZKM ERROR (4): \"" + zkmException.getMessage() + "\"" + JvmVersionMessages.LINE_SEPARATOR;
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldMethodSignatures(String text, String text2) {
        try {
            String text3;
            try {
                String[] strings = this.translator.getOriginalMethodSignatures(text, text2);
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("[");

                for (int i = 0; i < strings.length; i++) {
                    stringBuffer.append(strings[i]);
                    if (i < strings.length - 2) {
                        stringBuffer.append(", ");
                    } else if (i < strings.length - 1) {
                        stringBuffer.append(" or ");
                    }
                }

                stringBuffer.append("]");
                text3 = stringBuffer.toString();
            } catch (ZKMException zkmException) {
                text3 = "ZKM ERROR (3): \"" + zkmException.getMessage() + "\"" + JvmVersionMessages.LINE_SEPARATOR;
            }

            return text3;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getTranslatedStackTrace(String text) {
        return this.getTranslatedStackTrace(text, true, 2);
    }
}
