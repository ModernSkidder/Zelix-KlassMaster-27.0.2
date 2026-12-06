package com.zelix;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.SystemPropertiesFileLoader;
import com.zelix.klassmaster.engine.StartupErrorMessages;
import com.zelix.klassmaster.engine.ZKMApiBase;
import com.zelix.klassmaster.exceptions.CorruptHierarchyException;
import com.zelix.klassmaster.license.LicenseExpiredException;
import com.zelix.klassmaster.util.JavaRuntimeVersion;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class ZKM extends ZKMApiBase {
    private ZKM() {}

    public static void main(String[] stringArray) {
        try {
            boolean flag;
            Object file;
            Object printStream2;
            block24:
            {
                block23:
                {
                    block21:
                    {
                        SystemPropertiesFileLoader.loadSystemProperties();
                        if (!HiddenOptionFlags.DEBUG_REDIRECT_OUT) break block23;
                        printStream2 = null;
                        try {
                            file = new File(ZKMFileUtils.USER_DIR_FILE, "RedirectedOut_" + System.currentTimeMillis() + ".txt");
                            System.out.println("REDIRECTING System.out to '" + ((File) file).getAbsolutePath() + "'" + '\u0007');
                            printStream2 = new PrintStream(new BufferedOutputStream(new FileOutputStream((File) file), 4096), true);
                            ZKMApiBase.savedStdout = System.out;
                            System.setOut((PrintStream) printStream2);
                            ((PrintStream) printStream2).close();
                        } catch (IOException iOException) {
                            System.setOut(ZKMApiBase.savedStdout);
                            iOException.printStackTrace();
                            System.exit(1);
                            break block21;
                        } finally {
                            if (printStream2 != null) {
                                ((PrintStream) printStream2).close();
                            }
                        }
                        flag = HiddenOptionFlags.TEST_JVM_VERSION;
                        break block24;
                    }

                }
                flag = HiddenOptionFlags.TEST_JVM_VERSION;
            }
            if (flag && JavaRuntimeVersion.getRuntimeClassMajorVersion() < 52) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + StartupErrorMessages.JVM_VERSION_ERROR + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            }
            try {
                Class.forName("java.security.MessageDigest");
            } catch (ClassNotFoundException classNotFoundException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + StartupErrorMessages.MESSAGE_DIGEST_MISSING_ERROR + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            }
            printStream2 = new ObservableHolder();
            try {
                file = new Class[]{String[].class, ObservableHolder.class};
                Constructor<?> constructor = Class.forName(ZKMUtils.decodeHiddenString()).getConstructor((Class<?>[]) file);
                Object[] objectArray = new Object[]{stringArray, printStream2};
                constructor.newInstance(objectArray);
            } catch (InstantiationException instantiationException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (A). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            } catch (IllegalAccessException illegalAccessException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (B). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            } catch (NoClassDefFoundError noClassDefFoundError) {
                PrintStream printStream;
                String property;
                block27:
                {
                    block26:
                    {
                        block25:
                        {
                            property = System.getProperty("java.class.path");
                            if (property == null) break block25;
                            if (property.indexOf("ZKM.jar") == -1) break block26;
                            if (ZKMApiBase.isZkmJarInClasspath(property)) {
                                System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (C). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                                printStream = System.err;
                            } else {
                                System.err.println("Startup Error. (ZKM.jar not found where specified by classpath)");
                                printStream = System.err;
                            }
                            break block27;
                        }
                        System.err.println("Startup Error. (Check that ZKM.jar is in classpath) (2)");
                        printStream = System.err;
                        break block27;
                    }
                    System.err.println("Startup Error. (Check that ZKM.jar is in classpath) (1)");
                    printStream = System.err;
                }
                printStream.println("Classpath is: \"" + property + "\"");
                System.exit(1);
            } catch (InvocationTargetException invocationTargetException) {
                Throwable throwable;
                block29:
                {
                    block30:
                    {
                        block28:
                        {
                            throwable = invocationTargetException.getTargetException();
                            if (throwable instanceof LicenseExpiredException) break block28;
                            if (!(throwable instanceof CorruptHierarchyException)) break block29;
                            PrintWriter printWriter = (PrintWriter) ((ObservableHolder) printStream2).getValue();
                            System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (D). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                            System.err.println(StartupErrorMessages.LINE_SEPARATOR + throwable.getMessage() + StartupErrorMessages.LINE_SEPARATOR);
                            printWriter.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (D). Please report the problem to " + "bugs2@zelix.com");
                            printWriter.println(StartupErrorMessages.LINE_SEPARATOR + throwable.getMessage() + StartupErrorMessages.LINE_SEPARATOR);
                            Throwable throwable2 = throwable.getCause();
                            if (throwable2 == null) break block30;
                            throwable2.printStackTrace(printWriter);
                            break block30;
                        }
                        System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Evaluation has expired : " + throwable.getMessage() + StartupErrorMessages.LINE_SEPARATOR);
                        System.exit(1);
                    }
                    System.exit(1);
                }
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (D). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                ZKMApiBase.printTrimmedStackTrace(throwable, (PrintWriter) ((ObservableHolder) printStream2).getValue());
                System.exit(1);
            } catch (NoSuchMethodException noSuchMethodException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (E). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            } catch (Throwable throwable) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Unexpected Error (G). Please report the problem to " + "bugs2@zelix.com" + StartupErrorMessages.LINE_SEPARATOR);
                ZKMApiBase.printTrimmedStackTrace(throwable, (PrintWriter) ((ObservableHolder) printStream2).getValue());
                System.exit(1);
            }
            return;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
