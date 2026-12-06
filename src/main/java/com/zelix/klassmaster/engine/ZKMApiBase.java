package com.zelix.klassmaster.engine;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.SystemPropertiesFileLoader;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.license.LicenseExpiredException;
import com.zelix.klassmaster.util.JavaRuntimeVersion;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Hashtable;
import java.util.Map;
import java.util.Properties;
import java.util.StringTokenizer;

public abstract class ZKMApiBase extends StartupErrorMessages {
    public static PrintStream savedStdout;
    public static PrintStream savedStderr;

    protected ZKMApiBase() {}

    public static void run(String text, String text2, String text3, String text4, String text5, String text6,
            boolean flag, boolean flag2, Hashtable hashtable) throws Exception {
        Properties properties1 = toProperties(hashtable);
        run(text, text2, text3, text4, text5, (String) null, (String) null, text6, flag, flag2, properties1);
    }

    public static void run(String text, String text2, String text3, String text4, String text5, String text6,
            String text7, String text8, String text9, String text10, boolean flag, boolean flag2,
            Properties properties1) throws Exception {
        run(text, text2, text3, text4, text5, text6, text7, text8, text9, text10, flag, flag2, properties1, false);
    }

    public static void run(String text, String text2, String text3, String text4, String text5, String text6,
            String text7, String text8, boolean flag, boolean flag2) throws Exception {
        run(text, text2, text3, text4, text5, text6, text7, text8, flag, flag2, (Properties) null);
    }

    public static void showStackTraceTranslate() throws ClassNotFoundException, IllegalAccessException, InstantiationException, NoSuchMethodException, InvocationTargetException {
        Lookup lookup = MethodHandles.lookup();
        Class<?> class1 = Class.forName(ZKMUtils.decodeHiddenString());
        Object context = class1.newInstance();
        Class[] class2 = new Class[0];
        MethodType methodType1 = MethodType.methodType(void.class, class2);
        methodType1.parameterArray();
        try {
            try {
                lookup.findVirtual(class1, "showStackTraceTranslate", methodType1).invoke(context);
            } catch (Throwable throwable) {
                throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public static void run(File file1, String text, File file2, String text2,
            String text3) throws ZKMException, IOException {
        if (file2 == null) {
            throw new IllegalArgumentException("ZKM: Null output JAR file.");
        }

        if (text == null || text.length() <= 4) {
            throw new IllegalArgumentException("ZKM: Invalid input JAR file name: '" + text + "'");
        }

        if (text3 == null || text3.length() < 1) {
            throw new IllegalArgumentException("ZKM: Invalid project directory name: '" + text3 + "'");
        }

        if (text2 != null && text2.length() != 0) {
            SystemPropertiesFileLoader.loadSystemProperties();
            ObservableHolder observableHolder = new ObservableHolder();

            try {
                Class[] class1 = new Class[]{File.class, String.class, File.class, String.class, String.class, boolean.class, ObservableHolder.class};
                Constructor<?> constructor = Class.forName(ZKMUtils.decodeHiddenString()).getConstructor(class1);
                Object[] objects = new Object[]{file1, text, file2, text2, text3, Boolean.TRUE, observableHolder};
                constructor.newInstance(objects);
            } catch (InstantiationException instantiationException) {
                System.err.println("ZKM: Unexpected Error (A). Please report the problem to bugs2@zelix.com");
            } catch (IllegalAccessException illegalAccessException) {
                System.err.println("ZKM: Unexpected Error (B). Please report the problem to bugs2@zelix.com");
            } catch (NoClassDefFoundError noClassDefFoundError) {
                System.err.println("ZKM: Classpath is: \"" + text2 + "\"");
                System.err.println("ZKM: Unexpected Error (C). Please report the problem to bugs2@zelix.com");
            } catch (InvocationTargetException invocationTargetException) {
                Throwable throwable = invocationTargetException.getTargetException();
                if (throwable instanceof LicenseExpiredException) {
                    System.err.println("ERROR: ZKM Evaluation has expired: " + throwable.getMessage());
                } else if (throwable instanceof ZKMRuntimeException) {
                    System.err.println("ZKM: " + throwable.getMessage());
                } else {
                    printTrimmedStackTrace(throwable, (PrintWriter) observableHolder.getValue());
                    System.err.println("ZKM: Unexpected Error (D). Please report the problem to bugs2@zelix.com");
                }
            } catch (NoSuchMethodException noSuchMethodException) {
                System.err.println("ZKM: Unexpected Error (E). Please report the problem to bugs2@zelix.com");
            } catch (Throwable throwable1) {
                printTrimmedStackTrace(throwable1, (PrintWriter) observableHolder.getValue());
                System.err.println("ZKM: Unexpected Error (F). Please report the problem to bugs2@zelix.com");
            }
        } else {
            throw new IllegalArgumentException("ZKM: Invalid classpath: '" + text2 + "'");
        }
    }

    public static void printTrimmedStackTrace(Throwable throwable, PrintWriter printWriter) {
        String text = ZKMUtils.stackTraceToString(throwable);
        StringTokenizer stringTokenizer = new StringTokenizer(text, StartupErrorMessages.LINE_SEPARATOR);
        int index = stringTokenizer.countTokens();
        int count;
        if (index > 5) {
            count = index - 2;
        } else {
            count = index - 1;
        }

        if (index == 1) {
            String message = stringTokenizer.nextToken();
            System.err.println(message);
            if (printWriter != null) {
                printWriter.println(message);
            }
        } else {
            for (int i = 0; i < index; i++) {
                String message2 = stringTokenizer.nextToken();
                if (i < count) {
                    System.err.println(message2);
                    if (printWriter != null) {
                        printWriter.println(message2);
                    }
                }
            }
        }
    }

    public static void runWithProperties(String text, String text2, String text3, String text4, String text5,
            String text6, boolean flag, boolean flag2, Properties properties1) throws Exception {
        run(text, text2, text3, text4, text5, (String) null, (String) null, text6, (String) null, (String) null, flag, flag2, properties1);
    }

    public static void run(String text, Map map1) throws Exception {
        Properties properties1 = toProperties(map1);
        String text2 = (String) null;
        String text3 = (String) null;
        String text4 = (String) null;
        String text5 = (String) null;
        String text6 = (String) null;
        String text7 = (String) null;
        String text8 = (String) null;
        String text9 = (String) null;
        String text10 = (String) null;
        Properties properties2 = properties1;
        run(text, text2, text3, text4, text5, text6, text7, text8, text9, text10, true, false, properties2, true);
    }

    public static boolean isZkmJarInClasspath(String text) {
        if (text == null) {
            return false;
        }

        StringTokenizer stringTokenizer = new StringTokenizer(text, StartupErrorMessages.PATH_SEPARATOR);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            if (text2.endsWith("ZKM.jar") && new File(text2).exists()) {
                return true;
            }
        }

        return false;
    }

    public static void runWithHashtable(String text, String text2, boolean flag, boolean flag2,
            Hashtable hashtable) throws Exception {
        Properties properties1 = toProperties(hashtable);
        run(text, text2, (String) null, (String) null, (String) null, (String) null, (String) null, (String) null, flag, flag2, properties1);
    }

    public static void run(String text, String text2, boolean flag, boolean flag2) throws Exception {
        runWithHashtable(text, text2, flag, flag2, (Properties) null);
    }

    public static Properties toProperties(Map map1) {
        Properties properties1 = null;
        if (map1 != null) {
            properties1 = new Properties();
            properties1.putAll(map1);
        }

        return properties1;
    }

    public static void run(String text, String text2, String text3, String text4, String text5, String text6,
            String text7, String text8, boolean flag, boolean flag2, Properties properties1) throws Exception {
        run(text, text2, text3, text4, text5, text6, text7, text8, (String) null, (String) null, flag, flag2, properties1);
    }

    public static void run(String text, String text2, String text3, String text4, String text5, String text6,
            String text7, String text8, String text9, String text10, boolean flag, boolean flag2,
            Properties properties1, boolean flag3) throws Exception {
        SystemPropertiesFileLoader.loadSystemProperties();
        if (HiddenOptionFlags.TEST_JVM_VERSION && JavaRuntimeVersion.getRuntimeClassMajorVersion() < 52) {
            System.err.println(StartupErrorMessages.LINE_SEPARATOR + StartupErrorMessages.JVM_VERSION_ERROR + StartupErrorMessages.LINE_SEPARATOR);
            System.exit(1);
        }

        ObservableHolder observableHolder = new ObservableHolder();

        try {
            if (text9 != null && text9.trim().length() > 0) {
                PrintStream printStream = new PrintStream(new FileOutputStream(text9), true);
                savedStdout = System.out;
                System.setOut(printStream);
            }

            if (text10 != null && text10.trim().length() > 0 && savedStdout != null) {
                PrintStream printStream1;
                PrintStream printStream2;
                if (!new File(text9).getAbsolutePath().equals(new File(text10).getAbsolutePath())) {
                    printStream1 = new PrintStream(new FileOutputStream(text10), true);
                    printStream2 = System.err;
                } else {
                    printStream1 = System.out;
                    printStream2 = System.err;
                }

                savedStderr = printStream2;
                System.setErr(printStream1);
            }

            Class[] class1;
            Object[] objects;
            if (flag3) {
                class1 = new Class[]{String.class, Properties.class, ObservableHolder.class};
                objects = new Object[]{text, properties1, observableHolder};
            } else {
                class1 = new Class[]{
                        String.class,
                        String.class,
                        String.class,
                        String.class,
                        String.class,
                        String.class,
                        String.class,
                        String.class,
                        boolean.class,
                        boolean.class,
                        Properties.class,
                        ObservableHolder.class
                };
                objects = new Object[]{
                        text,
                        text2,
                        text3,
                        text4,
                        text5,
                        text6,
                        text7,
                        text8,
                        flag ? Boolean.TRUE : Boolean.FALSE,
                        flag2 ? Boolean.TRUE : Boolean.FALSE,
                        properties1,
                        observableHolder
                };
            }

            Class.forName(ZKMUtils.decodeHiddenString()).getConstructor(class1).newInstance(objects);
        } catch (InstantiationException instantiationException) {
            throw new Exception("ZKM: Unexpected Error (A). Please report the problem to bugs2@zelix.com");
        } catch (IllegalAccessException illegalAccessException) {
            throw new Exception("ZKM: Unexpected Error (B). Please report the problem to bugs2@zelix.com");
        } catch (NoClassDefFoundError noClassDefFoundError) {
            String property = System.getProperty("java.class.path");
            System.err.println("ZKM: Classpath is: \"" + property + "\"");
            if (property != null) {
                if (property.indexOf("ZKM.jar") == -1) {
                    throw new Exception("ZKM: Startup Error. (Check that ZKM.jar is in classpath) (1)");
                }

                if (isZkmJarInClasspath(property)) {
                    throw new Exception("ZKM: Unexpected Error (C). Please report the problem to bugs2@zelix.com");
                }

                throw new Exception("ZKM: Startup Error. (ZKM.jar not found where specified by classpath)");
            }

            throw new Exception("ZKM: Startup Error. (Check that ZKM.jar is in classpath) (2)");
        } catch (InvocationTargetException invocationTargetException) {
            Throwable throwable = invocationTargetException.getTargetException();
            if (throwable instanceof LicenseExpiredException) {
                throw new Exception("ZKM Evaluation has expired: " + throwable.getMessage());
            }

            if (throwable instanceof ZKMRuntimeException) {
                throw new Exception("ZKM: " + throwable.getMessage());
            }

            printTrimmedStackTrace(throwable, (PrintWriter) observableHolder.getValue());
            throw new Exception("ZKM: Unexpected Error (D). Please report the problem to bugs2@zelix.com");
        } catch (NoSuchMethodException noSuchMethodException) {
            throw new Exception("ZKM: Unexpected Error (E). Please report the problem to bugs2@zelix.com");
        } catch (Throwable throwable1) {
            printTrimmedStackTrace(throwable1, (PrintWriter) observableHolder.getValue());
            throw new Exception("ZKM: Unexpected Error (F). Please report the problem to bugs2@zelix.com");
        } finally {
            PrintStream printStream3;
            if (savedStderr != null) {
                if (savedStderr != System.err) {
                    System.setErr(savedStderr);
                    printStream3 = savedStdout;
                } else {
                    printStream3 = savedStdout;
                }
            } else {
                printStream3 = savedStdout;
            }

            if (printStream3 != null && savedStdout != System.out) {
                System.setOut(savedStdout);
            }
        }
    }

    public static void runWithHashtable(String text, String text2, String text3, String text4, String text5,
            String text6, String text7, String text8, boolean flag, boolean flag2, Hashtable hashtable) throws Exception {
        Properties properties1 = toProperties(hashtable);
        run(text, text2, text3, text4, text5, text6, text7, text8, flag, flag2, properties1);
    }
}
