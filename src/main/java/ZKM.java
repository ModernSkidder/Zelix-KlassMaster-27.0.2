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

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class ZKM extends ZKMApiBase {

    private ZKM() {
    }

    public static void main(String[] strings) {
        try {
            SystemPropertiesFileLoader.loadSystemProperties();

            boolean testJvmVersion;
            if (HiddenOptionFlags.DEBUG_REDIRECT_OUT) {
                PrintStream printStream = null;
                try {
                    File file = new File(ZKMFileUtils.USER_DIR_FILE, "RedirectedOut_" + System.currentTimeMillis() + ".txt");
                    System.out.println("REDIRECTING System.out to '" + file.getAbsolutePath() + "'" + '\u0007');
                    printStream = new PrintStream(new BufferedOutputStream(new FileOutputStream(file), 4096), true);
                    ZKMApiBase.savedStdout = System.out;
                    System.setOut(printStream);
                } catch (IOException ioException) {
                    System.setOut(ZKMApiBase.savedStdout);
                    ioException.printStackTrace();
                    System.exit(1);
                }

                if (printStream != null) {
                    printStream.close();
                }
                testJvmVersion = HiddenOptionFlags.TEST_JVM_VERSION;
            } else {
                testJvmVersion = HiddenOptionFlags.TEST_JVM_VERSION;
            }

            if (testJvmVersion && JavaRuntimeVersion.getRuntimeClassMajorVersion() < 52) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + StartupErrorMessages.JVM_VERSION_ERROR
                        + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            }

            try {
                Class.forName("java.security.MessageDigest");
            } catch (ClassNotFoundException classNotFoundException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR + StartupErrorMessages.MESSAGE_DIGEST_MISSING_ERROR
                        + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            }

            ObservableHolder observableHolder = new ObservableHolder();

            try {
                Class[] parameterTypes = new Class[]{String[].class, ObservableHolder.class};
                Constructor<?> constructor = Class.forName(ZKMUtils.decodeHiddenString()).getConstructor(parameterTypes);
                Object[] arguments = new Object[]{strings, observableHolder};
                constructor.newInstance(arguments);
            } catch (InstantiationException instantiationException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR
                        + "Unexpected Error (A). Please report the problem to bugs2@zelix.com"
                        + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            } catch (IllegalAccessException illegalAccessException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR
                        + "Unexpected Error (B). Please report the problem to bugs2@zelix.com"
                        + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            } catch (NoClassDefFoundError noClassDefFoundError) {
                String classPath = System.getProperty("java.class.path");
                if (classPath != null) {
                    if (classPath.indexOf("ZKM.jar") == -1) {
                        System.err.println("Startup Error. (Check that ZKM.jar is in classpath) (1)");
                    } else if (ZKMApiBase.isZkmJarInClasspath(classPath)) {
                        System.err.println(StartupErrorMessages.LINE_SEPARATOR
                                + "Unexpected Error (C). Please report the problem to bugs2@zelix.com"
                                + StartupErrorMessages.LINE_SEPARATOR);
                    } else {
                        System.err.println("Startup Error. (ZKM.jar not found where specified by classpath)");
                    }
                } else {
                    System.err.println("Startup Error. (Check that ZKM.jar is in classpath) (2)");
                }

                System.err.println("Classpath is: \"" + classPath + "\"");
                System.exit(1);
            } catch (InvocationTargetException invocationTargetException) {
                Throwable throwable = invocationTargetException.getTargetException();
                if (throwable instanceof LicenseExpiredException) {
                    System.err.println(StartupErrorMessages.LINE_SEPARATOR + "Evaluation has expired : "
                            + throwable.getMessage() + StartupErrorMessages.LINE_SEPARATOR);
                    System.exit(1);
                } else if (throwable instanceof CorruptHierarchyException) {
                    PrintWriter printWriter = (PrintWriter) observableHolder.getValue();
                    System.err.println(StartupErrorMessages.LINE_SEPARATOR
                            + "Unexpected Error (D). Please report the problem to bugs2@zelix.com"
                            + StartupErrorMessages.LINE_SEPARATOR);
                    System.err.println(StartupErrorMessages.LINE_SEPARATOR + throwable.getMessage()
                            + StartupErrorMessages.LINE_SEPARATOR);
                    printWriter.println(StartupErrorMessages.LINE_SEPARATOR
                            + "Unexpected Error (D). Please report the problem to bugs2@zelix.com");
                    printWriter.println(StartupErrorMessages.LINE_SEPARATOR + throwable.getMessage()
                            + StartupErrorMessages.LINE_SEPARATOR);
                    Throwable cause = throwable.getCause();
                    if (cause != null) {
                        cause.printStackTrace(printWriter);
                    }

                    System.exit(1);
                } else {
                    System.err.println(StartupErrorMessages.LINE_SEPARATOR
                            + "Unexpected Error (D). Please report the problem to bugs2@zelix.com"
                            + StartupErrorMessages.LINE_SEPARATOR);
                    ZKMApiBase.printTrimmedStackTrace(throwable, (PrintWriter) observableHolder.getValue());
                    System.exit(1);
                }
            } catch (NoSuchMethodException noSuchMethodException) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR
                        + "Unexpected Error (E). Please report the problem to bugs2@zelix.com"
                        + StartupErrorMessages.LINE_SEPARATOR);
                System.exit(1);
            } catch (Throwable throwable2) {
                System.err.println(StartupErrorMessages.LINE_SEPARATOR
                        + "Unexpected Error (G). Please report the problem to bugs2@zelix.com"
                        + StartupErrorMessages.LINE_SEPARATOR);
                ZKMApiBase.printTrimmedStackTrace(throwable2, (PrintWriter) observableHolder.getValue());
                System.exit(1);
            }
        } catch (Throwable throwable3) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable3);
        }
    }
}
