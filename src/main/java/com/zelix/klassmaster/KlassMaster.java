package com.zelix.klassmaster;

import com.zelix.klassmaster.archive.TempFileManager;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.license.LicenseDetails;
import com.zelix.klassmaster.log.ConsoleLogReporter;
import com.zelix.klassmaster.log.ConsoleMessageReporter;
import com.zelix.klassmaster.log.LoadLogWriterTask;
import com.zelix.klassmaster.proguard.ProGuardConfigTranslator;
import com.zelix.klassmaster.proguard.ProGuardInputTranslator;
import com.zelix.klassmaster.proguard.ProGuardOptionNames;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.ScriptPreprocessor;
import com.zelix.klassmaster.script.ZKMScriptTokenMgrError;
import com.zelix.klassmaster.script.parser.ZKMScriptParseException;
import com.zelix.klassmaster.script.parser.ZKMScriptParser;
import com.zelix.klassmaster.script.parser.ast.ZKMScriptASTInput;
import com.zelix.klassmaster.ui.StartupDialogCallback;
import com.zelix.klassmaster.ui.ZKMMainWindow;
import com.zelix.klassmaster.ui.component.SwingUtils;
import com.zelix.klassmaster.ui.dialog.EvaluationLicenseDialog;
import com.zelix.klassmaster.util.*;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Properties;
import java.util.StringTokenizer;

public class KlassMaster extends LicenseDetails {
    public static final String EVALUATION_SUFFIX = "";
    public static Font defaultFont;
    public static PrintStream savedStdout;
    public static String validatedExpiryCode;
    public static String defaultMidletScript = "trimExclude public *.* extends javax.microedition.midlet.MIDlet;"
            + HiddenOptionFlags.LINE_SEPARATOR
            + HiddenOptionFlags.LINE_SEPARATOR
            + "trim        deleteSourceFileAttributes=true"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            deleteAnnotationAttributes=true"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            deleteDeprecatedAttributes=true"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            deleteUnknownAttributes=false;"
            + HiddenOptionFlags.LINE_SEPARATOR
            + HiddenOptionFlags.LINE_SEPARATOR
            + "exclude     public *.^* extends javax.microedition.midlet.MIDlet;"
            + HiddenOptionFlags.LINE_SEPARATOR
            + HiddenOptionFlags.LINE_SEPARATOR
            + "obfuscate   changeLogFileOut=\"ChangeLog.txt\""
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            obfuscateFlow=aggressive"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            encryptStringLiterals=none"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            collapsePackagesWithDefault=\"\""
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            exceptionObfuscation=light"
            + HiddenOptionFlags.LINE_SEPARATOR
            + "            lineNumbers=delete;";
    public static long activeInstanceId = -1L;
    public String[] bannerLines;
    public String bannerTitle;

    public KlassMaster(String[] strings, ObservableHolder observableHolder) throws ZKMException, IOException {
        acquireInstanceLock();
        ObservableHolder observableHolder1 = new ObservableHolder();
        if (strings.length == 0) {
            this.startGui(observableHolder);
        } else if (!HiddenOptionFlags.PROGUARD_STYLE && !this.isProGuardStyleInput(strings, observableHolder1)) {
            String text = null;
            String text2 = null;
            String text3 = null;
            String text4 = null;
            String text5 = null;
            String text6 = null;
            String text7 = null;
            String text8 = null;
            boolean flag = false;
            boolean flag2 = false;
            String text9 = null;

            for (int i = 0; i < strings.length; i++) {
                if (i == strings.length - 1) {
                    if (strings[i].equalsIgnoreCase("-?")) {
                        this.printUsageAndExit();
                    } else if (strings[i].startsWith("-")) {
                        this.failWithUsage("\"" + strings[i] + "\" is not a valid ZKM Script file name");
                    }

                    text = strings[i];
                } else if (strings[i].equalsIgnoreCase("-p")) {
                    flag = true;
                } else if (strings[i].equalsIgnoreCase("-v")) {
                    flag2 = true;
                } else if (strings[i].equalsIgnoreCase("-?")) {
                    this.printUsageAndExit();
                } else if (strings[i].toLowerCase().startsWith("-l")) {
                    if (++i < strings.length) {
                        text2 = strings[i];
                        if (text2.startsWith("-")) {
                            this.failWithUsage("\"" + text2 + "\" is not a valid log file name");
                        }
                    } else {
                        this.failWithUsage("Missing log file name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-tl")) {
                    if (++i < strings.length) {
                        text3 = strings[i];
                        if (text3.startsWith("-")) {
                            this.failWithUsage("\"" + text3 + "\" is not a valid trim log file name");
                        }
                    } else {
                        this.failWithUsage("Missing trim log file name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-de")) {
                    if (++i < strings.length) {
                        text4 = strings[i];
                        if (text4.startsWith("-")) {
                            this.failWithUsage("\"" + text4 + "\" is not a valid default exclude file name");
                        }
                    } else {
                        this.failWithUsage("Missing default exclude file name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-dte")) {
                    if (++i < strings.length) {
                        text5 = strings[i];
                        if (text5.startsWith("-")) {
                            this.failWithUsage("\"" + text5 + "\" is not a valid default trim exclude file name");
                        }
                    } else {
                        this.failWithUsage("Missing default trim exclude file name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-dpe")) {
                    if (++i < strings.length) {
                        text6 = strings[i];
                        if (text6.startsWith("-")) {
                            this.failWithUsage("\"" + text6 + "\" is not a valid default method parameter changes exclude file name");
                        }
                    } else {
                        this.failWithUsage("Missing default method parameter changes exclude file name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-dpo")) {
                    if (++i < strings.length) {
                        text7 = strings[i];
                        if (text7.startsWith("-")) {
                            this.failWithUsage("\"" + text7 + "\" is not a valid default method parameter obfuscation exclude file name");
                        }
                    } else {
                        this.failWithUsage("Missing default method parameter changes exclude file name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-dd")) {
                    if (++i < strings.length) {
                        text8 = strings[i];
                        if (text8.startsWith("-")) {
                            this.failWithUsage("\"" + text8 + "\" is not a valid 'default directory' name");
                        }
                    } else {
                        this.failWithUsage("Missing 'files directory' name");
                    }
                } else if (strings[i].toLowerCase().startsWith("-ro")) {
                    if (++i < strings.length) {
                        text9 = strings[i];
                        if (text9.startsWith("-")) {
                            this.failWithUsage("\"" + text9 + "\" is not a valid stdout redirect file name");
                        }
                    } else {
                        this.failWithUsage("Missing stdout redirect file name");
                    }
                } else {
                    this.failWithUsage("\"" + strings[i] + "\" is not a valid parameter");
                }
            }

            if (text == null) {
                this.failWithUsage("Missing ZKM Script file name");
            }

            boolean evaluationLicense = isEvaluationLicense();
            ObservableHolder observableHolder2 = new ObservableHolder();
            ObservableHolder observableHolder3 = new ObservableHolder();

            try {
                if (text9 != null) {
                    redirectStdout(text9);
                }

                Object printWriter = null;
                Boolean boolean5 = false;
                ObservableHolder observableHolder7 = observableHolder;
                Boolean boolean4 = false;
                Boolean boolean3 = evaluationLicense;
                Boolean boolean2 = false;
                ObservableHolder observableHolder6 = observableHolder3;
                ObservableHolder observableHolder5 = observableHolder2;
                this.executeScript(
                        text,
                        text2,
                        text3,
                        text4,
                        text5,
                        text6,
                        text7,
                        text8,
                        flag2,
                        flag,
                        (Properties) null,
                        observableHolder5,
                        observableHolder6,
                        boolean2,
                        boolean3,
                        boolean4,
                        observableHolder7,
                        boolean5,
                        (PrintWriter) printWriter
                );
            } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
                System.err.println(zkmScriptTokenMgrError.getMessage());
                ScriptEnvironment scriptEnvironment3 = (ScriptEnvironment) observableHolder2.getValue();
                if (scriptEnvironment3 != null) {
                    scriptEnvironment3.getLogWriter().println(zkmScriptTokenMgrError.getMessage());
                    System.exit(1);
                } else {
                    System.exit(1);
                }
            } catch (ZKMScriptParseException zkmScriptParseException) {
                System.err.println(zkmScriptParseException.getMessage());
                ScriptEnvironment scriptEnvironment2 = (ScriptEnvironment) observableHolder2.getValue();
                if (scriptEnvironment2 != null) {
                    scriptEnvironment2.getLogWriter().println(zkmScriptParseException.getMessage());
                    System.exit(1);
                } else {
                    System.exit(1);
                }
            } catch (ZKMProcessingException zkmProcessingException) {
                System.err.println(zkmProcessingException.getMessage());
                System.exit(1);
            } finally {
                if (savedStdout != null && savedStdout != System.out) {
                    System.setOut(savedStdout);
                }

                try {
                    BufferedReader bufferedReader = (BufferedReader) observableHolder3.getValue();
                    if (bufferedReader != null) {
                        bufferedReader.close();
                    }
                } catch (IOException iOException) {}

                releaseInstanceLock();
            }

            ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment1 != null) {
                scriptEnvironment1.closeLog();
                System.exit(0);
            } else {
                System.exit(0);
            }
        } else {
            String text10;
            PrintStream printStream;
            if (observableHolder1.isValueNull()) {
                text10 = "System property 'ZKM_PROGUARD_STYLE' is set to 'true'.";
                printStream = System.out;
            } else {
                text10 = (String) observableHolder1.getValue();
                printStream = System.out;
            }

            printStream.println(ZKMUtils.getBracketedTimestamp() + " Treating input as " + "ProGuard" + " style input because " + text10);
            Boolean boolean1 = true;
            ObservableHolder observableHolder4 = observableHolder;
            this.runProGuardStyle(strings, (Properties) null, observableHolder4, boolean1);
        }
    }

    public KlassMaster() {}

    public KlassMaster(String text, Properties properties1,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        String[] strings = new String[]{"-include", text};
        this.runProGuardStyle(strings, properties1, observableHolder, true);
    }

    public KlassMaster(File file1, String text, File file2, String text2, String text3, boolean flag,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        acquireInstanceLock();
        boolean evaluationLicense = isEvaluationLicense();
        ObservableHolder observableHolder1 = new ObservableHolder();
        ObservableHolder observableHolder2 = new ObservableHolder();
        ClassRepository classRepository1 = null;

        try {
            String text4 = this.writeGeneratedScript(text3, text2, file1, text);
            classRepository1 = this.executeScript(
                    text4,
                    "ZKM_log.txt",
                    "ZKM_TrimLog.txt",
                    (String) null,
                    (String) null,
                    (String) null,
                    (String) null,
                    text3,
                    flag,
                    false,
                    (Properties) null,
                    observableHolder1,
                    observableHolder2,
                    true,
                    evaluationLicense,
                    true,
                    observableHolder,
                    false,
                    (PrintWriter) null
            );
            ScriptEnvironment scriptEnvironment6 = (ScriptEnvironment) observableHolder1.getValue();
            PrintWriter printWriter = scriptEnvironment6.getLogWriter();
            String bracketedTimestamp = ZKMUtils.getBracketedTimestamp();
            ConsoleLogReporter consoleLogReporter = new ConsoleLogReporter(printWriter, bracketedTimestamp.length(), scriptEnvironment6);
            NoOpCallback noOpCallback = NoOpCallback.getInstance();
            printWriter.println(bracketedTimestamp + " Saving all classes into \"" + file2 + "\"");
            System.out.println(bracketedTimestamp + " Saving " + classRepository1.getTotalClassCount() + " classes...");
            classRepository1.saveAll(3, false, false, (String) null, file2.getParentFile(), consoleLogReporter, scriptEnvironment6, noOpCallback);
        } catch (IOException iOException1) {
            ScriptEnvironment scriptEnvironment5 = (ScriptEnvironment) observableHolder1.getValue();
            if (scriptEnvironment5 != null) {
                scriptEnvironment5.getLogWriter().println(iOException1.getMessage());
            }

            throw new ZKMRuntimeException(iOException1.toString());
        } catch (ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            ScriptEnvironment scriptEnvironment4 = (ScriptEnvironment) observableHolder1.getValue();
            if (scriptEnvironment4 != null) {
                scriptEnvironment4.getLogWriter().println(zkmScriptTokenMgrError.getMessage());
            }

            throw new ZKMRuntimeException(zkmScriptTokenMgrError.getMessage());
        } catch (ZKMScriptParseException zkmScriptParseException) {
            ScriptEnvironment scriptEnvironment3 = (ScriptEnvironment) observableHolder1.getValue();
            if (scriptEnvironment3 != null) {
                scriptEnvironment3.getLogWriter().println(zkmScriptParseException.getMessage());
            }

            throw new ZKMRuntimeException(zkmScriptParseException.getMessage());
        } catch (ZKMProcessingException zkmProcessingException) {
            ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) observableHolder1.getValue();
            if (scriptEnvironment1 != null) {
                scriptEnvironment1.getLogWriter().println(zkmProcessingException.getMessage());
            }

            throw new ZKMRuntimeException(zkmProcessingException.getMessage());
        } finally {
            try {
                BufferedReader bufferedReader = (BufferedReader) observableHolder2.getValue();
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
            } catch (IOException iOException) {}

            if (classRepository1 != null) {
                classRepository1.releaseResources();
            }

            releaseInstanceLock();
        }

        ScriptEnvironment scriptEnvironment2 = (ScriptEnvironment) observableHolder1.getValue();
        if (scriptEnvironment2 != null) {
            scriptEnvironment2.closeLog();
        }
    }

    public KlassMaster(final String s, final String text, final String text2, final String text3, final String text4,
            final String text5, final String text6, final String text7, final boolean b, final boolean flag,
            final Properties properties, final ObservableHolder observableHolder) throws ZKMException, IOException {
        acquireInstanceLock();
        final boolean evaluationLicense = isEvaluationLicense();
        final ObservableHolder observableHolder2 = new ObservableHolder();
        final ObservableHolder observableHolder3 = new ObservableHolder();
        try {
            final ClassRepository executeScript = this.executeScript(s, text, text2, text3, text4, text5, text6, text7, b, flag, properties, observableHolder2, observableHolder3, true, evaluationLicense, false, observableHolder, false, null);
            try {
                final BufferedReader bufferedReader = (BufferedReader) observableHolder3.getValue();
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
            } catch (final IOException exception) {}
            if (executeScript != null) {
                executeScript.releaseResources();
            }
            releaseInstanceLock();
        } catch (final ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            final ScriptEnvironment scriptEnvironment = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment != null) {
                scriptEnvironment.getLogWriter().println(zkmScriptTokenMgrError.getMessage());
            }
            throw new ZKMRuntimeException(zkmScriptTokenMgrError.getMessage());
        } catch (final ZKMScriptParseException exception2) {
            final ScriptEnvironment scriptEnvironment2 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment2 != null) {
                scriptEnvironment2.getLogWriter().println(exception2.getMessage());
            }
            throw new ZKMRuntimeException(exception2.getMessage());
        } catch (final ZKMProcessingException exception3) {
            final ScriptEnvironment scriptEnvironment3 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment3 != null) {
                scriptEnvironment3.getLogWriter().println(exception3.getMessage());
            }
            throw new ZKMRuntimeException(exception3.getMessage());
        } finally {
            try {
                final BufferedReader bufferedReader2 = (BufferedReader) observableHolder3.getValue();
                if (bufferedReader2 != null) {
                    bufferedReader2.close();
                }
            } catch (final IOException exception4) {}
            releaseInstanceLock();
        }
        final ScriptEnvironment scriptEnvironment4 = (ScriptEnvironment) observableHolder2.getValue();
        if (scriptEnvironment4 != null) {
            scriptEnvironment4.closeLog();
        }
    }

    public static Image getLogoImage(Component component2) {
        String text;
        if (!SystemEnvironmentConstants.OS_NAME.equals("SunOS")
                && !SystemEnvironmentConstants.OS_NAME.equals("Solaris")
                && !SystemEnvironmentConstants.OS_NAME.equals("HP_UX")) {
            text = "2.gif";
        } else {
            text = "3.gif";
        }

        return component2.getToolkit().getImage(HiddenOptionFlags.USER_PREFERENCES.getClass().getResource(text));
    }

    public static String filterExistingPaths(String text) {
        StringBuffer stringBuffer = new StringBuffer();
        StringTokenizer stringTokenizer = new StringTokenizer(text, SystemEnvironmentConstants.PATH_SEPARATOR_String);

        while (stringTokenizer.hasMoreTokens()) {
            String text2 = stringTokenizer.nextToken();
            if (new File(text2).exists()) {
                if (stringBuffer.length() > 0) {
                    stringBuffer.append(SystemEnvironmentConstants.PATH_SEPARATOR_String);
                }

                stringBuffer.append(text2);
            }
        }

        return stringBuffer.toString();
    }

    public static String getSavedClasspath() {
        String classpath = HiddenOptionFlags.USER_PREFERENCES.getClasspath();
        if (classpath != null && classpath.length() > 0) {
            classpath = filterExistingPaths(classpath);
        } else {
            classpath = System.getProperty("java.class.path");
        }

        return classpath;
    }

    public static void redirectStdout(String text) throws ZKMProcessingException {
        if (text != null && text.trim().length() > 0) {
            try {
                PrintStream printStream = new PrintStream(new FileOutputStream(text), true);
                savedStdout = System.out;
                System.setOut(printStream);
            } catch (IOException iOException) {
                throw new ZKMProcessingException(iOException.toString());
            }
        }
    }

    public static synchronized void releaseInstanceLock() {
        long currentThreadId = ZKMUtils.getCurrentThreadId();
        if (activeInstanceId != -1L && currentThreadId == activeInstanceId) {
            activeInstanceId = -1L;
        }
    }

    public static Font getDefaultFont() {
        Font font;
        if (defaultFont == null) {
            defaultFont = new Font("Dialog", 0, 12);
            font = defaultFont;
        } else {
            font = defaultFont;
        }

        return font;
    }

    public static String checkEvaluationExpiry(String text, String text2, String text3,
            Object context) throws ZKMException, IOException {
        validatedExpiryCode = text;
        return "";
    }

    public static boolean isEvaluationLicense() {
        return false;
    }

    public static void writeEnvironmentInfo(PrintWriter printWriter, Properties properties1) {
        Properties properties3;
        if (properties1 != null) {
            ZKMUtils.listProperties("extra", properties1, printWriter);
            printWriter.println();
            properties3 = System.getProperties();
        } else {
            properties3 = System.getProperties();
        }

        Properties properties2 = properties3;
        ZKMUtils.listProperties("system", properties2, printWriter);
        printWriter.println();
        printWriter.println("defaultCharset=" + Charset.defaultCharset());
        printWriter.println();
        long index = Runtime.getRuntime().maxMemory();
        if (index > -1L) {
            printWriter.println("Maximum memory is " + index / 1024L + "K.");
            printWriter.println();
        }

        try {
            List<String> list1 = ManagementFactory.getRuntimeMXBean().getInputArguments();
            if (!list1.isEmpty()) {
                printWriter.println("JVM options: " + ZKMUtils.toQuotedListString(list1));
                printWriter.println();
            }
        } catch (Throwable throwable) {}

        if (HiddenOptionFlags.USE_PARALLEL) {
            if (HiddenOptionFlags.PROCESSOR_COUNT >= 2) {
                printWriter.println("Parallel processing active. " + HiddenOptionFlags.PROCESSOR_COUNT + " processors available.");
                printWriter.println();
            } else {
                printWriter.println("Only " + HiddenOptionFlags.PROCESSOR_COUNT + " processors available.");
                printWriter.println();
            }
        }
    }

    public static synchronized void acquireInstanceLock() {
        long currentThreadId = ZKMUtils.getCurrentThreadId();
        if (activeInstanceId != -1L && currentThreadId != activeInstanceId) {
            throw new ZKMRuntimeException(
                    "Zelix KlassMaster is not thread safe. If you need to run more than once instance concurrently then each instance must run in a separate JVM with different 'java.io.tmpdir' System property values."
            );
        }

        activeInstanceId = currentThreadId;
    }

    public boolean containsUncommentedText(final String s) {
        BufferedReader bufferedReader = null;
        try {
            bufferedReader = new BufferedReader(new StringReader(s));
            String text;
            while ((text = bufferedReader.readLine()) != null) {
                final int index = text.indexOf("//");
                if (index > -1) {
                    text = text.substring(0, index);
                }
                if (text.indexOf("-injars") > -1) {
                    try {
                        bufferedReader.close();
                    } catch (final IOException exception) {}
                    return true;
                }
            }
            try {
                bufferedReader.close();
            } catch (final IOException exception2) {}
        } catch (final IOException exception3) {} finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (final IOException exception4) {}
            }
        }
        return false;
    }

    public void printUsageAndFail() {
        this.printUsage(System.err);
        System.exit(1);
    }

    public void printBanner(PrintStream printStream) {
        printStream.println(this.bannerTitle);
        if (this.bannerLines != null) {
            int index = 0;
            int index2 = 0;

            for (String[] strings = this.bannerLines; index2 < strings.length; strings = this.bannerLines) {
                String text = this.bannerLines[index];
                printStream.println(ZKMStringUtils.pad(
                        text, 82, text.length() + ZKMUtils.getBracketedTimestamp().length() + 1, 32
                ));
                index2 = ++index;
            }
        }
    }

    @Override
    public String getLicenseField(Object context, Object integer) {
        int value = (Integer) integer;
        String licenseToken = this.getLicenseToken();
        return "58#\\u0001\\u00031*\\u0001<\\u000erm".equals(licenseToken) ? this.getRawLicenseField(value).trim() : null;
    }

    public void reportFatalError(String text, boolean flag) {
        System.err.println("ERROR: " + text);
        if (flag) {
            System.exit(1);
        } else {
            throw new RuntimeException("ERROR: " + text);
        }
    }

    public void printUsageAndExit() {
        this.printUsage(System.out);
        System.exit(0);
    }

    public void showMainWindow(ZKMMainWindow zkmMainWindow) throws ZKMException, IOException {
        zkmMainWindow.setEnabled(true);
        if (!zkmMainWindow.isVisible()) {
            SwingUtils.setVisibleOnEdt(zkmMainWindow);
        }

        zkmMainWindow.showInitialHelper();
    }

    public void initBannerText() throws ZKMException, IOException {
        if (this.bannerTitle == null || this.bannerLines == null) {
            String text = "Zelix KlassMaster" + EVALUATION_SUFFIX + " " + "27.0.2";
            Integer integer = 1;
            String licenseField = this.getLicenseField(30828586125445L, integer);
            this.bannerTitle = ZKMUtils.getBracketedTimestamp() + " " + text + (licenseField != null && !licenseField.equals("none") ? " - License #" + licenseField : "");
            Integer integer1 = 3;
            String licenseField2 = this.getLicenseField(30828586125445L, integer1);
            String licenseField3 = checkEvaluationExpiry(this.getEncodedExpiryTime(), this.getEncodedEvaluationPeriod(), this.getEncodedGracePeriod(), this);
            if (licenseField3 != null && licenseField3.length() > 0) {
                licenseField2 = licenseField2 + " " + licenseField3;
            }
            Integer integer2 = 5;
            licenseField3 = this.getLicenseField(30828586125445L, integer2);
            Integer integer3 = 7;
            String licenseField4 = this.getLicenseField(30828586125445L, integer3);
            if (licenseField2 != null) {
                int value = licenseField2.indexOf("(");
                if (value == -1) {
                    this.bannerLines = new String[5];
                    this.bannerLines[0] = licenseField2;
                    this.bannerLines[1] = licenseField3;
                    this.bannerLines[2] = licenseField4;
                    this.bannerLines[3] = "Copyright 1997-2026 Zelix Pty Ltd (47 078 740 093)";
                    this.bannerLines[4] = "All rights reserved";
                } else {
                    this.bannerLines = new String[6];
                    this.bannerLines[0] = licenseField2.substring(0, value);
                    this.bannerLines[1] = licenseField2.substring(value);
                    this.bannerLines[2] = licenseField3;
                    this.bannerLines[3] = licenseField4;
                    this.bannerLines[4] = "Copyright 1997-2026 Zelix Pty Ltd (47 078 740 093)";
                    this.bannerLines[5] = "All rights reserved";
                }
            }
        }
    }

    public String writeGeneratedScript(final String parent, final String text, final Object context,
            final String text2) throws ZKMException, IOException {
        final File tempFile = TempFileManager.createTempFile();
        PrintWriter printWriter = null;
        try {
            printWriter = new PrintWriter(new FileWriter(tempFile));
            printWriter.println("classpath   \"" + text + "\"; //added automatically");
            printWriter.println("open        \"" + context + "\" //added automatically");
            printWriter.println("            \"" + text2 + "\"; //added automatically");
            final File file = new File(parent, "script.txt");
            if (file.exists()) {
                printWriter.println("//Reading from '" + file.getAbsoluteFile() + "'");
                BufferedReader openReader = null;
                try {
                    openReader = ZKMFileUtils.openReader(file, HiddenOptionFlags.SCRIPT_ENCODING);
                    String line;
                    while ((line = openReader.readLine()) != null) {
                        printWriter.println(line);
                    }
                } finally {
                    if (openReader != null) {
                        try {
                            openReader.close();
                        } catch (final IOException exception) {}
                    }
                }
            } else {
                printWriter.println("//Using internal default script. '" + file.getAbsolutePath() + "' not found");
                printWriter.println(KlassMaster.defaultMidletScript);
            }
            printWriter.flush();
            printWriter.close();
        } finally {
            if (printWriter != null) {
                printWriter.flush();
                printWriter.close();
            }
        }
        return tempFile.getAbsolutePath();
    }

    public void runProGuardStyle(final String[] array, final Properties properties,
            final ObservableHolder observableHolder, final boolean b) throws ZKMException, IOException {
        acquireInstanceLock();
        final boolean evaluationLicense = isEvaluationLicense();
        final ObservableHolder observableHolder2 = new ObservableHolder();
        final ObservableHolder observableHolder3 = new ObservableHolder();
        final ObservableHolder observableHolder4 = new ObservableHolder();
        final ObservableHolder observableHolder5 = new ObservableHolder();
        if (!ProGuardConfigTranslator.createPreliminaryLogFile(array, observableHolder4, observableHolder5)) {
            this.reportFatalError((String) observableHolder5.getValue(), b);
        }
        final File file = (File) observableHolder4.getValue();
        System.out.println(ZKMUtils.getBracketedTimestamp() + " Preliminary log file name is '" + file.getAbsolutePath() + "'");
        PrintWriter printWriter = null;
        try {
            final ObservableHolder observableHolder6 = new ObservableHolder();
            final ObservableHolder observableHolder7 = new ObservableHolder();
            final ObservableHolder observableHolder8 = new ObservableHolder();
            final BooleanFlag booleanFlag = new BooleanFlag();
            printWriter = new PrintWriter(new FileWriter(file), true);
            writeEnvironmentInfo(printWriter, null);
            this.initBannerText();
            this.writeBanner(printWriter);
            final ClassRepository executeScript = this.executeScript(ProGuardInputTranslator.translateCommandLine(array, properties, observableHolder6, observableHolder7, observableHolder8, booleanFlag, file.getAbsolutePath(), printWriter, b), observableHolder6.isValueNull() ? "ZKM_log.txt" : ((String) observableHolder6.getValue()), observableHolder7.isValueNull() ? "ZKM_TrimLog.txt" : ((String) observableHolder7.getValue()), null, null, null, null, (String) observableHolder8.getValue(), booleanFlag.getValue(), false, null, observableHolder2, observableHolder3, !b, evaluationLicense, false, observableHolder, true, printWriter);
            try (final BufferedReader bufferedReader = (BufferedReader) observableHolder3.getValue()) {} catch (final IOException exception) {}
            if (executeScript != null) {
                executeScript.releaseResources();
            }
            final ScriptEnvironment scriptEnvironment = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment != null) {
                scriptEnvironment.closeLog();
            }
            printWriter.close();
            releaseInstanceLock();
        } catch (final IOException exception2) {
            final ScriptEnvironment scriptEnvironment2 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment2 != null) {
                scriptEnvironment2.getLogWriter().println(exception2.getMessage());
            }
            if (b) {
                System.err.println(exception2.toString());
                System.exit(1);
                return;
            }
            throw new ZKMRuntimeException(exception2.toString());
        } catch (final ZKMScriptTokenMgrError zkmScriptTokenMgrError) {
            final ScriptEnvironment scriptEnvironment3 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment3 != null) {
                scriptEnvironment3.getLogWriter().println(zkmScriptTokenMgrError.getMessage());
            }
            if (b) {
                System.err.println(zkmScriptTokenMgrError.toString());
                System.exit(1);
                return;
            }
            throw new ZKMRuntimeException(zkmScriptTokenMgrError.toString());
        } catch (final ZKMScriptParseException exception3) {
            final ScriptEnvironment scriptEnvironment4 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment4 != null) {
                scriptEnvironment4.getLogWriter().println(exception3.getMessage());
            }
            if (b) {
                System.err.println(exception3.toString());
                System.exit(1);
                return;
            }
            throw new ZKMRuntimeException(exception3.toString());
        } catch (final ZKMProcessingException exception4) {
            final ScriptEnvironment scriptEnvironment5 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment5 != null) {
                scriptEnvironment5.getLogWriter().println(exception4.getMessage());
            }
            if (b) {
                System.err.println(exception4.toString());
                System.exit(1);
                return;
            }
            throw new ZKMRuntimeException(exception4.toString());
        } finally {
            try (final BufferedReader bufferedReader2 = (BufferedReader) observableHolder3.getValue()) {} catch (final IOException exception5) {}
            final ScriptEnvironment scriptEnvironment6 = (ScriptEnvironment) observableHolder2.getValue();
            if (scriptEnvironment6 != null) {
                scriptEnvironment6.closeLog();
            }
            if (printWriter != null) {
                printWriter.close();
            }
            releaseInstanceLock();
        }
    }

    public void showStackTraceTranslate() {}

    public void writeBanner(PrintWriter printWriter) {
        printWriter.println(this.bannerTitle);
        if (this.bannerLines != null) {
            int index = 0;
            int index2 = 0;

            for (String[] strings = this.bannerLines; index2 < strings.length; strings = this.bannerLines) {
                printWriter.println(ZKMStringUtils.pad(this.bannerLines[index], 82, this.bannerLines[index].length() + ZKMUtils.getBracketedTimestamp().length() + 1, 32));
                index2 = ++index;
            }
        }
    }

    public void printUsage(PrintStream printStream) {
        printStream.println();
        printStream.println("Usage: java -jar ZKM.jar [[-options] <scriptFileName>]");
        printStream.println();
        printStream.println("Where <scriptFileName> is name of ZKM Script file to execute (non-GUI mode).");
        printStream.println();
        printStream.println("   If all options and <scriptFileName> are missing then start in GUI mode.");
        printStream.println();
        printStream.println("Where the options are:");
        printStream.println("   -?\tDisplay usage");
        printStream.println("   -p\tOnly parse the ZKM Script file (Don't execute it)");
        printStream.println("   -v\tTurn on verbose mode");
        printStream.println("   -l <logFileName>");
        printStream.println("     \tUse specified log file. Default name is 'ZKM_log.txt'");
        printStream.println("   -tl <trimLogFileName>");
        printStream.println("     \tUse specified trim log file.");
        printStream.println("     \tDefault name is 'ZKM_TrimLog.txt'");
        printStream.println("   -de <defaultExcludeFileName>");
        printStream.println("     \tUse specified 'default exclusions' file.");
        printStream.println("     \tDefault name is 'defaultExclude.txt'");
        printStream.println("   -dte <defaultTrimExcludeFileName>");
        printStream.println("     \tUse specified 'default trim exclusions' file.");
        printStream.println("     \tDefault name is 'defaultTrimExclude.txt'");
        printStream.println("   -dpe <defaultMethodParameterChangesExcludeFileName>");
        printStream.println("     \tUse specified 'default method parameter changes exclusions' file.");
        printStream.println("     \tDefault name is 'defaultMethodParameterChangesExclude.txt'");
        printStream.println("   -dpo <defaultMethodParameterObfuscationExcludeFileName>");
        printStream.println("     \tUse specified 'default method parameter obfuscation exclusions' file.");
        printStream.println("     \tDefault name is 'defaultMethodParameterChangesExclude.txt'");
        printStream.println("   -dd <defaultDirectoryName>");
        printStream.println("     \tUse specified directory for reading and writing files");
        printStream.println("     \tthat have not be specified with an absolute path.");
        printStream.println("     \tDefaults to current working directory.");
        printStream.println("   -ro <fileName>");
        printStream.println("     \tRedirect stdout to the specified file. Redirects messages and warnings.");
        printStream.println("     \tErrors will still be written to stderr.");
        printStream.println();
    }

    public void startGui(ObservableHolder observableHolder) throws ZKMException, IOException {
        boolean evaluationLicense = isEvaluationLicense();
        boolean flag = false;
        if (HiddenOptionFlags.LAF_NAME != null) {
            try {
                UIManager.setLookAndFeel(HiddenOptionFlags.LAF_NAME);
                flag = true;
            } catch (Exception exception1) {}
        }

        if (!flag) {
            String crossPlatformLookAndFeelClassName;
            if (HiddenOptionFlags.USER_PREFERENCES.isCrossPlatformLookAndFeel()) {
                crossPlatformLookAndFeelClassName = UIManager.getCrossPlatformLookAndFeelClassName();
            } else {
                crossPlatformLookAndFeelClassName = UIManager.getSystemLookAndFeelClassName();
            }

            if (crossPlatformLookAndFeelClassName != null) {
                try {
                    UIManager.setLookAndFeel(crossPlatformLookAndFeelClassName);
                } catch (Exception exception) {}
            }
        }

        ObservableHolder observableHolder1 = new ObservableHolder();
        String savedClasspath = getSavedClasspath();
        ZKMClasspath zkmClasspath = new ZKMClasspath(savedClasspath);
        ClassRepository classRepository1 = new ClassRepository(observableHolder1, zkmClasspath, false, evaluationLicense, ZKMFileUtils.caseSensitiveFileSystem, false, this);
        BooleanFlag booleanFlag = new BooleanFlag(false);
        ObservableHolder observableHolder2 = new ObservableHolder();
        ObservableHolder observableHolder3 = new ObservableHolder();
        boolean value = zkmClasspath.locateRuntimeClasses(observableHolder3, observableHolder2);
        if (value) {
            HiddenOptionFlags.USER_PREFERENCES.setClasspath(zkmClasspath.getClasspath());
            HiddenOptionFlags.USER_PREFERENCES.savePreferences();
            classRepository1.loadObjectMethods();
        }

        booleanFlag.setValue(value);
        ConsoleMessageReporter consoleMessageReporter = new ConsoleMessageReporter();
        NoOpCallback noOpCallback = NoOpCallback.getInstance();
        ObservableHolder observableHolder4 = new ObservableHolder();
        if (!ZKMFileUtils.canWriteAndReadFile("ZKM_log.txt", observableHolder4)) {
            consoleMessageReporter.reportError(
                    "ERROR:", "Log file \"ZKM_log.txt\" could not be created, modified and read. : '" + (String) observableHolder4.getValue() + "' (A)"
            );
        }

        PrintWriter printWriter = null;

        try {
            printWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream("ZKM_log.txt"), "UTF-8"), true);
        } catch (IOException iOException) {
            consoleMessageReporter.reportError("ERROR:", "Couldn't open ZKM_log.txt : " + iOException.getClass().getName());
        }

        PrintWriter printWriter1 = printWriter;
        observableHolder.setValue(printWriter1);
        ZKMUtils.listProperties(System.getProperties(), printWriter1);
        printWriter1.println();
        long index = Runtime.getRuntime().maxMemory();
        if (index > -1L) {
            printWriter1.println("Maximum memory is " + index / 1024L + "K.");
            printWriter1.println();
        }

        try {
            List<String> list1 = ManagementFactory.getRuntimeMXBean().getInputArguments();
            if (!list1.isEmpty()) {
                printWriter1.println("JVM options: " + ZKMUtils.toQuotedListString(list1));
                printWriter1.println();
            }
        } catch (Throwable throwable) {}

        if (HiddenOptionFlags.USE_PARALLEL) {
            if (HiddenOptionFlags.PROCESSOR_COUNT >= 2) {
                printWriter1.println("Parallel processing active. " + HiddenOptionFlags.PROCESSOR_COUNT + " processors available.");
                printWriter1.println();
            } else {
                printWriter1.println("Only " + HiddenOptionFlags.PROCESSOR_COUNT + " processors available.");
                printWriter1.println();
            }
        }

        this.initBannerText();
        this.printBanner(System.out);
        this.writeBanner(printWriter1);
        if (value) {
            if (!observableHolder3.isValueNull()) {
                printWriter1.println(ZKMUtils.getBracketedTimestamp() + " Using \"" + (String) observableHolder3.getValue() + "\" as path to java.lang.Object (A)");
            } else if (!observableHolder2.isValueNull()) {
                printWriter1.println(ZKMUtils.getBracketedTimestamp() + " Using \"" + (String) observableHolder2.getValue() + "\" as path to java.lang.Object (B)");
            }
        }

        LoadLogWriterTask loadLogWriterTask = new LoadLogWriterTask(this, consoleMessageReporter, classRepository1, noOpCallback, printWriter1);
        new Thread(loadLogWriterTask).start();
        ZKMMainWindow zkmMainWindow = new ZKMMainWindow(
                "Zelix KlassMaster" + EVALUATION_SUFFIX, classRepository1, observableHolder1, zkmClasspath, printWriter1, HiddenOptionFlags.USER_PREFERENCES
        );
        classRepository1.addObserver(zkmMainWindow);
        Dimension dimension = zkmMainWindow.getSize();
        dimension.width--;
        zkmMainWindow.setSize(dimension);
        // The licence window is always shown first; it is only a splash-style
        // agreement screen now, it no longer carries any evaluation/expiry data.
        new EvaluationLicenseDialog(zkmMainWindow, this, new StartupDialogCallback(this));
    }

    public boolean isProGuardStyleInput(String[] strings,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        for (int i = 0; i < strings.length; i++) {
            if (ProGuardOptionNames.PROGUARD_SPECIFIC_OPTIONS.contains(strings[i])) {
                observableHolder.setValue("the command line option '" + strings[i] + "' is present.");
                return true;
            }
        }

        for (int i = 0; i < strings.length; i++) {
            if (strings[i].length() > 0 && strings[i].charAt(0) != '-') {
                boolean flag = false;
                if (strings[i].charAt(0) == '@') {
                    flag = true;
                    strings[i] = strings[i].substring(1);
                }

                try {
                    File file1 = new File(strings[i]);
                    String text = ZKMFileUtils.readFileAsString(file1, ZKMFileUtils.DEFAULT_ENCODING);
                    if (this.containsUncommentedText(text)) {
                        observableHolder.setValue("file '" + file1.getAbsolutePath() + "' contains " + "ProGuard" + " command '" + "-injars" + "'");
                        if (strings[i].charAt(0) != '@') {
                            if (!flag) {
                                System.out
                                        .println(
                                                ZKMUtils.getBracketedTimestamp()
                                                        + " "
                                                        + "WARNING:"
                                                        + " Prepending '@' to front of command line argument '"
                                                        + strings[i]
                                                        + "' to make it valid "
                                                        + "ProGuard"
                                                        + " style input."
                                        );
                            }

                            strings[i] = '@' + strings[i];
                        }

                        return true;
                    }
                } catch (AssertionFailedException assertionFailedException) {
                    throw assertionFailedException;
                } catch (Throwable throwable) {}
            }
        }

        return false;
    }

    public void failWithUsage(String text) {
        System.err.println();
        System.err.println("ERROR: " + text);
        this.printUsageAndFail();
    }

    public ClassRepository executeScript(String text, String text2, String text3, String text4, String text5,
            String text6, String text7, String text8, boolean flag, boolean flag2, Properties properties1,
            ObservableHolder observableHolder, ObservableHolder observableHolder1, boolean flag3, boolean flag4,
            boolean flag5, ObservableHolder observableHolder2, boolean flag6,
            PrintWriter printWriter) throws ZKMException, ZKMScriptParseException, IOException {
        ObservableHolder observableHolder3 = new ObservableHolder();
        ZKMClasspath zkmClasspath = new ZKMClasspath(System.getProperty("java.class.path"));
        ClassRepository classRepository1 = new ClassRepository(observableHolder3, zkmClasspath, flag, flag4, ZKMFileUtils.caseSensitiveFileSystem, flag6, this);
        ScriptEnvironment scriptEnvironment1 = new ScriptEnvironment(
                classRepository1, zkmClasspath, flag, text2, text3, text4, text5, text6, text7, text8, flag3, flag5, flag6
        );
        observableHolder.setValue(scriptEnvironment1);
        String logFileName = scriptEnvironment1.getLogFileName();
        File file1 = scriptEnvironment1.getDefaultDirectory();
        String text9 = ZKMFileUtils.resolveDotRelativePath(ZKMFileUtils.normalizeSeparators(text), file1);
        File file2;
        if (ZKMFileUtils.isRelativePath(text9)) {
            file2 = new File(file1, text9);
        } else {
            file2 = new File(text9);
        }

        ObservableHolder observableHolder4 = new ObservableHolder();
        ObservableHolder observableHolder5 = new ObservableHolder();
        boolean flag7 = zkmClasspath.locateRuntimeClasses(observableHolder5, observableHolder4);
        if (flag7) {
            classRepository1.loadObjectMethods();
        }

        PrintWriter printWriter1 = scriptEnvironment1.getLogWriter();
        observableHolder2.setValue(printWriter1);
        if (printWriter != null) {
            printWriter.println();
            printWriter.println(
                    ZKMUtils.getBracketedTimestamp() + " Default directory set to '" + scriptEnvironment1.getDefaultDirectory().getAbsolutePath() + "'"
            );
            printWriter.println(ZKMUtils.getBracketedTimestamp() + ' ' + "Zelix KlassMaster" + " log file is '" + logFileName + "'");
        }

        if (flag) {
            writeEnvironmentInfo(printWriter1, properties1);
        }

        if (flag7) {
            if (!observableHolder5.isValueNull()) {
                printWriter1.println(ZKMUtils.getBracketedTimestamp() + " Using \"" + (String) observableHolder5.getValue() + "\" as path to java.lang.Object (C)");
            } else if (!observableHolder4.isValueNull()) {
                printWriter1.println(ZKMUtils.getBracketedTimestamp() + " Using \"" + (String) observableHolder4.getValue() + "\" as path to java.lang.Object (D)");
            }
        }

        this.initBannerText();
        this.printBanner(System.out);
        this.writeBanner(printWriter1);
        System.out.println(ZKMUtils.getBracketedTimestamp() + " Preprocessing ZKM Script file...");
        printWriter1.println(
                ZKMUtils.getBracketedTimestamp() + " Preprocessing ZKM Script file \"" + TempFileManager.replaceTempPaths(file2.getAbsolutePath()) + "\""
        );
        ScriptPreprocessor scriptPreprocessor = new ScriptPreprocessor(file2.getAbsolutePath(), properties1);
        BufferedReader bufferedReader = scriptPreprocessor.createReader();
        observableHolder1.setValue(bufferedReader);
        PrintStream printStream;
        if (flag) {
            printWriter1.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
            printWriter1.println(scriptPreprocessor.getProcessedText());
            printWriter1.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
            printWriter1.println();
            printStream = System.out;
        } else {
            printStream = System.out;
        }

        printStream.println(ZKMUtils.getBracketedTimestamp() + " Parsing ZKM Script file...");
        printWriter1.println(ZKMUtils.getBracketedTimestamp() + " Parsing ZKM Script file \"" + file2.getAbsolutePath() + "\"");

        try {
            ZKMFileUtils.copyStreamToTempFile(new BufferedInputStream(new FileInputStream(new File(logFileName))), logFileName);
        } catch (IOException iOException) {}

        ZKMScriptASTInput zkmScriptASTInput = (ZKMScriptASTInput) new ZKMScriptParser(bufferedReader).Input();
        if (flag5) {
            File file3 = new File(text8, "script.txt");
            if (zkmScriptASTInput.countSaveStatements() > 0) {
                printStream = System.out;
                StringBuilder stringBuilder1 = new StringBuilder();
                int count = ZKMUtils.getBracketedTimestamp().length();
                Integer integer = 32;
                printStream.println(
                        stringBuilder1.append(ZKMStringUtils.repeatChar(count, integer))
                                .append("WARNING: Detected a save statement in '")
                                .append(file3)
                                .append("'. It is unnecessary when using the plugin.")
                                .toString()
                );
                stringBuilder1 = new StringBuilder();
                count = ZKMUtils.getBracketedTimestamp().length();
                Integer integer1 = 32;
                printWriter1.println(
                        stringBuilder1.append(ZKMStringUtils.repeatChar(count, integer1))
                                .append("WARNING: Detected a save statement in '")
                                .append(file3)
                                .append("'. It is unnecessary when using the plugin.")
                                .toString()
                );
            }

            if (zkmScriptASTInput.countLoadStatements() > 1) {
                printStream = System.err;
                StringBuilder stringBuilder = new StringBuilder();
                int count2 = ZKMUtils.getBracketedTimestamp().length();
                Integer integer2 = 32;
                printStream.println(
                        stringBuilder.append(ZKMStringUtils.repeatChar(count2, integer2))
                                .append("ERROR: Detected an 'open' statement in '")
                                .append(file3)
                                .append("'. The plugin MUST specify the JAR to be opened.")
                                .toString()
                );
                stringBuilder = new StringBuilder();
                count2 = ZKMUtils.getBracketedTimestamp().length();
                Integer integer3 = 32;
                printWriter1.println(
                        stringBuilder.append(ZKMStringUtils.repeatChar(count2, integer3))
                                .append("ERROR: Detected an 'open' statement in '")
                                .append(file3)
                                .append("'. The plugin MUST specify the JAR to be opened.")
                                .toString()
                );
                printWriter1.flush();
            } else {
                printWriter1.flush();
            }
        } else {
            printWriter1.flush();
        }

        if (!flag2 && !HiddenOptionFlags.PARSE_ONLY) {
            zkmScriptASTInput.execute(null, scriptEnvironment1);
        }

        String message = ZKMUtils.getBracketedTimestamp() + " Terminating normally.";
        message = message + scriptEnvironment1.takeMessageSuffix();
        System.out.println(message + " See \"" + logFileName + "\" for more detail.");
        printWriter1.println(message);
        return classRepository1;
    }
}
