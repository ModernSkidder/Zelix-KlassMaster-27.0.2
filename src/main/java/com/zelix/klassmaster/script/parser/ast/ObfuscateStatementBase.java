package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.DirectoryFileLister;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.changelog.AbstractChangeLog;
import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.config.ChangeLogInputFile;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.config.ObfuscateOptions;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.LogMessageReporter;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.proguard.ProGuardMappingTranslator;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingParseException;
import com.zelix.klassmaster.proguard.mapping.parser.ProGuardMappingParser;
import com.zelix.klassmaster.proguard.mapping.parser.ast.ProGuardMappingASTInput;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ListMultimap;
import com.zelix.klassmaster.util.NoOpCallback;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.SystemEnvironmentConstants;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public abstract class ObfuscateStatementBase extends KeyValueStatementNode {
    public ObfuscateStatementBase() {
        super(56);
    }

    public void applyRandomize(ObfuscateOptions obfuscateOptions1) {
        obfuscateOptions1.z = false;
        List list1 = super.parameterValues.getValues("randomize");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("true")) {
                obfuscateOptions1.z = true;
            }
        }
    }

    public Reader readChangeLogFile(File file1) throws ZKMException, IOException {
        String text = ChangeLogMapping.readChangeLogEncoding(file1);
        BufferedReader bufferedReader = null;
        StringBuffer stringBuffer = new StringBuffer();

        try {
            if (text != null) {
                bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file1), text));
            } else {
                bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file1)));
            }

            String text2;
            while ((text2 = bufferedReader.readLine()) != null) {
                stringBuffer.append(text2);
                stringBuffer.append(HiddenOptionFlags.LINE_SEPARATOR);
            }
        } finally {
            bufferedReader.close();
        }

        return new StringReader(stringBuffer.toString());
    }

    public abstract void applyStatementOptions(ObfuscateOptions obfuscateOptions1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException;

    public String translateProGuardMapping(String text, ScriptEnvironment scriptEnvironment1) throws ZKMException {
        BufferedReader bufferedReader = null;

        try {
            bufferedReader = ZKMFileUtils.openReaderForPath(text);
            new ProGuardMappingParser(bufferedReader);
            ProGuardMappingASTInput proGuardMappingASTInput = (ProGuardMappingASTInput) ProGuardMappingParser.Input();
            ProGuardMappingTranslator proGuardMappingTranslator = new ProGuardMappingTranslator(text);
            proGuardMappingASTInput.translate(null, proGuardMappingTranslator);
            String text2 = proGuardMappingTranslator.buildChangeLog();
            ObservableHolder observableHolder = new ObservableHolder();
            File file1 = ZKMFileUtils.writeStringToTempFile(text2, observableHolder);
            if (file1 != null) {
                scriptEnvironment1.logMessage(
                        "Mapping file '" + text + "' into " + "Zelix KlassMaster" + " format : '" + (String) observableHolder.getValue() + "'"
                );
                return file1.getAbsolutePath();
            }

            scriptEnvironment1.logSeriousError_v(
                    "Error creating temporary file while translating '"
                            + text
                            + "' into "
                            + "Zelix KlassMaster"
                            + " format : '"
                            + (String) observableHolder.getValue()
                            + "'"
            );
        } catch (IOException iOException1) {
            scriptEnvironment1.logSeriousError_v(
                    "Error translating '" + text + "' into " + "Zelix KlassMaster" + " format : '" + iOException1.getMessage() + "' (A)"
            );
        } catch (ProGuardMappingParseException proGuardMappingParseException) {
            scriptEnvironment1.logSeriousError_v(
                    "Error translating '" + text + "' into " + "Zelix KlassMaster" + " format : '" + proGuardMappingParseException.getMessage() + "' (B)"
            );
        } finally {
            try {
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
            } catch (IOException iOException) {}
        }

        return text;
    }

    public abstract void executeObfuscation(List list1, List list2, ObfuscateOptions obfuscateOptions1,
            ScriptEnvironment scriptEnvironment1, NoOpCallback noOpCallback,
            MessageReporter messageReporter1) throws ZKMException, IOException;

    public boolean isProGuardMappingFile(String text, ScriptEnvironment scriptEnvironment1) {
        try {
            String text2 = ZKMFileUtils.readFileAsString(new File(text));
            return text2.indexOf("->") != -1 && text2.indexOf("=>") == -1;
        } catch (IOException iOException) {
            scriptEnvironment1.logSeriousError_v("Error reading file '" + text + "'");
            return false;
        }
    }

    public String getFirstParameterValue(Object context) {
        List list1 = super.parameterValues.getValues(context);
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            return text != null && text.length() > 0 ? text : null;
        }
        return null;
    }

    public void checkChangeLogFileClash(String text, String text2, String text3, ScriptEnvironment scriptEnvironment1) {
        if (text.equals(text2) || !ZKMFileUtils.caseSensitiveFileSystem && text.equalsIgnoreCase(text2)) {
            scriptEnvironment1.logFatalError(
                    "Change log file \""
                            + text
                            + "\" clashes with "
                            + text3
                            + " file name in \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
            );
        }
    }

    public abstract String getProgressVerb();

    public void applyAggressiveMethodRenaming(ObfuscateOptions obfuscateOptions1) {
        obfuscateOptions1.w = false;
        List list1 = super.parameterValues.getValues("aggressiveMethodRenaming");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("true")) {
                obfuscateOptions1.w = true;
            }
        }
    }

    @Override
    public final void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int warningCount = (Integer) integer2;
        int bc = (Integer) integer3;
        int messageCount = (Integer) integer;
        ClassRepository classRepository1 = scriptEnvironment1.getClassRepository();
        if (!classRepository1.isOpened()) {
            scriptEnvironment1.logFatalError(
                    "Attempt to use \"" + this.getStatementName() + "\" statement at line " + this.getStatementLine() + " before opening classes"
            );
        } else if (classRepository1.hasNoClassesOpened()) {
            scriptEnvironment1.logFatalError(
                    "Attempt to use \"" + this.getStatementName() + "\" statement at line " + this.getStatementLine() + " with no classes opened"
            );
        } else if (!classRepository1.isOpenedWithoutErrors()) {
            scriptEnvironment1.logFatalError(
                    "Attempt to use \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + " with unusable classes : "
                            + classRepository1.getOpenErrorMessage()
            );
        } else if (!classRepository1.hasProgramClasses()) {
            scriptEnvironment1.logMessage(
                    "Only module-info.class classes opened. Statement \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + " will have no effect."
            );
            return;
        }

        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        LogMessageReporter logMessageReporter = new LogMessageReporter(scriptEnvironment1, ZKMScriptSimpleNode.getTimestampPrefix().length());
        NoOpCallback noOpCallback = NoOpCallback.getInstance();
        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " " + this.getProgressVerb() + " classes...";
        printWriter.println(message);
        System.out.println(message);
        ObfuscateOptions obfuscateOptions1 = new ObfuscateOptions();
        this.applyChangeLogFileIn(obfuscateOptions1, scriptEnvironment1);
        this.applyChangeLogFileOut(obfuscateOptions1, scriptEnvironment1);
        this.applyAggressiveMethodRenaming(obfuscateOptions1);
        this.applyRandomize(obfuscateOptions1);
        this.applyAllClassesOpened(obfuscateOptions1);
        this.applyKeepInnerClassInfo(obfuscateOptions1);
        List list1 = scriptEnvironment1.getExcludeStatements();
        List list2 = scriptEnvironment1.getUnexcludeStatements();
        this.applyStatementOptions(obfuscateOptions1, scriptEnvironment1);
        ObfuscateStatementBase obfuscateStatementBase1;
        ScriptEnvironment scriptEnvironment2;
        int bg;
        int bh;
        int bi;
        String text;
        if (scriptEnvironment1.isVerbose()) {
            StringBuffer stringBuffer = new StringBuffer();
            if (obfuscateOptions1.e) {
                stringBuffer.append("\tlooseChangeLogFileIn=");
            } else {
                stringBuffer.append("\tchangeLogFileIn=");
            }

            if (obfuscateOptions1.g != null && obfuscateOptions1.g.length != 0) {
                int bd = 0;
                int bf = bd;

                for (ChangeLogInputFile[] changeLogInputFiles = obfuscateOptions1.g; bf < changeLogInputFiles.length; changeLogInputFiles = obfuscateOptions1.g) {
                    if (bd > 0) {
                        stringBuffer.append(", ");
                    }

                    stringBuffer.append("\"" + obfuscateOptions1.g[bd].getFileName() + "\"");
                    bf = ++bd;
                }
            } else {
                stringBuffer.append("\"\"");
            }

            printWriter.println(stringBuffer.toString());
            printWriter.println("\tchangeLogFileOut=\"" + obfuscateOptions1.f + "\"");
            printWriter.println("\taggressiveMethodRenaming=" + obfuscateOptions1.w);
            printWriter.println("\trandomize=" + obfuscateOptions1.z);
            printWriter.println("\tallClassesOpened=" + obfuscateOptions1.A);
            String text2 = null;
            switch (obfuscateOptions1.b) {
                case 0:
                    text2 = "true";
                    break;
                case 1:
                    text2 = "false";
                    break;
                case 2:
                    text2 = "ifNameNotObfuscated";
            }

            printWriter.println("\tkeepInnerClassInfo=" + text2);
            obfuscateStatementBase1 = this;
            scriptEnvironment2 = scriptEnvironment1;
            bg = messageCount;
            bh = warningCount;
            bi = bc;
            text = "in parse of";
        } else {
            obfuscateStatementBase1 = this;
            scriptEnvironment2 = scriptEnvironment1;
            bg = messageCount;
            bh = warningCount;
            bi = bc;
            text = "in parse of";
        }

        obfuscateStatementBase1.printMessageSummary(scriptEnvironment2, bg, bh, bi, text);
        messageCount = scriptEnvironment1.getMessageCount();
        warningCount = scriptEnvironment1.getWarningCount();
        bc = scriptEnvironment1.getErrorCount();
        int seriousErrorCount = scriptEnvironment1.getSeriousErrorCount();
        this.executeObfuscation(list1, list2, obfuscateOptions1, scriptEnvironment1, noOpCallback, logMessageReporter);
        if (obfuscateOptions1.h != null) {
            obfuscateOptions1.h.close();
            obfuscateOptions1.h = null;
        }

        this.printMessageSummary(scriptEnvironment1, messageCount, warningCount, bc, "while executing");
        if (scriptEnvironment1.getSeriousErrorCount() > seriousErrorCount) {
            logMessageReporter.reportFatalErrorWithDetail(
                    "FATAL ERROR:",
                    "Serious Errors detected during execution of '" + this.getStatementName() + "' statement.",
                    scriptEnvironment1.getSeriousErrorsText()
            );
        }
    }

    public void applyChangeLogFileIn(ObfuscateOptions obfuscateOptions1,
            ScriptEnvironment scriptEnvironment1) throws ZKMException {
        obfuscateOptions1.g = null;
        List list1 = null;
        if (super.parameterValues.containsKey("changeLogFileIn")) {
            list1 = super.parameterValues.getValues("changeLogFileIn");
        } else if (super.parameterValues.containsKey("looseChangeLogFileIn")) {
            list1 = super.parameterValues.getValues("looseChangeLogFileIn");
            obfuscateOptions1.e = true;
        }

        ArrayList arrayList = new ArrayList();
        if (list1 != null) {
            for (int i = 0; i < list1.size(); i++) {
                String text = (String) list1.get(i);
                if (text != null && text.length() > 0) {
                    String text2 = ZKMFileUtils.normalizeSeparators(text);
                    File file1;
                    if (ZKMFileUtils.isRelativePath(text2)) {
                        file1 = new File(scriptEnvironment1.getDefaultDirectory(), text2);
                    } else {
                        file1 = new File(text2);
                    }

                    if (file1.isDirectory()) {
                        scriptEnvironment1.logFatalError(
                                "Input change log file cannot be a directory : \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getStatementLine()
                                        + " : \""
                                        + file1.getAbsolutePath()
                                        + "\""
                        );
                    }

                    String absolutePath = file1.getAbsolutePath();
                    String logFileName = scriptEnvironment1.getLogFileName();
                    this.checkChangeLogFileClash(absolutePath, logFileName, "ZKM log", scriptEnvironment1);
                    String trimLogFileName = scriptEnvironment1.getTrimLogFileName();
                    this.checkChangeLogFileClash(absolutePath, trimLogFileName, "trim log", scriptEnvironment1);
                    ChangeLogInputFile changeLogInputFile;
                    if (scriptEnvironment1.isProGuardMappingInputEnabled() && this.isProGuardMappingFile(absolutePath, scriptEnvironment1)) {
                        String text3 = this.translateProGuardMapping(absolutePath, scriptEnvironment1);
                        changeLogInputFile = new ChangeLogInputFile(text3);
                        file1 = new File(text3);
                        absolutePath = file1.getAbsolutePath();
                    } else {
                        changeLogInputFile = new ChangeLogInputFile(text);
                    }

                    try {
                        changeLogInputFile.setReader(this.readChangeLogFile(file1));
                        arrayList.add(changeLogInputFile);
                    } catch (IOException iOException) {
                        scriptEnvironment1.logFatalError(
                                "Change log file \""
                                        + absolutePath
                                        + "\" could not be opened in \""
                                        + this.getStatementName()
                                        + "\" statement at line "
                                        + this.getStatementLine()
                                        + " : "
                                        + iOException
                                        + " : (1)"
                        );
                    }
                }
            }

            if (arrayList.size() > 0) {
                obfuscateOptions1.g = ((com.zelix.klassmaster.config.ChangeLogInputFile[]) (arrayList.toArray(new ChangeLogInputFile[arrayList.size()])));
            }
        }
    }

    public void applyKeepInnerClassInfo(ObfuscateOptions obfuscateOptions1) {
        obfuscateOptions1.b = 1;
        List list1 = super.parameterValues.getValues("keepInnerClassInfo");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null) {
                if (text.equals("true")) {
                    obfuscateOptions1.b = 0;
                } else if (text.equals("ifNameNotObfuscated")) {
                    obfuscateOptions1.b = 2;
                }
            }
        }
    }

    public void applyAllClassesOpened(ObfuscateOptions obfuscateOptions1) {
        obfuscateOptions1.A = true;
        List list1 = super.parameterValues.getValues("allClassesOpened");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("false")) {
                obfuscateOptions1.A = false;
            }
        }
    }

    @Override
    public boolean isParameterAccepted(Object delegatingParameterNode2, Object scriptEnvironment) {
        DelegatingParameterNode delegatingParameterNode = (DelegatingParameterNode) delegatingParameterNode2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        String parameterName = delegatingParameterNode.getParameterName();
        ListMultimap listMultimap;
        if (super.parameterValues.containsKey("changeLogFileIn")) {
            if (parameterName.equals("looseChangeLogFileIn")) {
                scriptEnvironment1.logError(
                        "\"changeLogFileIn\" and \"looseChangeLogFileIn\" appear in \""
                                + this.getStatementName()
                                + "\" statement at line "
                                + this.getStatementLine()
                                + ". They are mutually exclusive. Only \""
                                + "changeLogFileIn"
                                + "\" will be used. (3)"
                );
                return false;
            }

            listMultimap = super.parameterValues;
        } else {
            listMultimap = super.parameterValues;
        }

        if (listMultimap.containsKey("looseChangeLogFileIn") && parameterName.equals("changeLogFileIn")) {
            scriptEnvironment1.logError(
                    "\"looseChangeLogFileIn\" and \"changeLogFileIn\" appear in \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + ". They are mutually exclusive. Only \""
                            + "looseChangeLogFileIn"
                            + "\" will be used. (4)"
            );
            return false;
        }
        return true;
    }

    public void applyChangeLogFileOut(ObfuscateOptions obfuscateOptions1, ScriptEnvironment scriptEnvironment1) {
        List list1 = super.parameterValues.getValues("changeLogFileOut");
        if (list1 == null) {
            list1 = super.parameterValues.getValues("changeLogFile");
        }

        obfuscateOptions1.h = null;
        if (list1 != null && list1.size() > 0) {
            obfuscateOptions1.f = ((String) list1.get(0)).trim();
        } else {
            obfuscateOptions1.f = "ChangeLog.txt";
        }

        if (obfuscateOptions1.f.length() > 0) {
            String text = ZKMFileUtils.normalizeSeparators(obfuscateOptions1.f);
            File file1 = null;

            try {
                if (ZKMFileUtils.isRelativePath(text)) {
                    file1 = new File(scriptEnvironment1.getDefaultDirectory(), text);
                } else {
                    file1 = new File(text);
                }

                String absolutePath;
                String text2;
                if (file1.isDirectory()) {
                    scriptEnvironment1.logFatalError(
                            "Change log file cannot be a directory : \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getStatementLine()
                                    + " : \""
                                    + file1.getAbsolutePath()
                                    + "\""
                    );
                    absolutePath = text;
                    text2 = SystemEnvironmentConstants.FILE_SEPARATOR;
                } else {
                    absolutePath = text;
                    text2 = SystemEnvironmentConstants.FILE_SEPARATOR;
                }

                int index = absolutePath.lastIndexOf(text2);
                if (index > 0) {
                    String text3 = text.substring(0, index);
                    DirectoryFileLister.ensureDirectoryExists(text3);
                    absolutePath = file1.getAbsolutePath();
                } else {
                    absolutePath = file1.getAbsolutePath();
                }

                String text4 = absolutePath;
                String logFileName = scriptEnvironment1.getLogFileName();
                this.checkChangeLogFileClash(text4, logFileName, "ZKM log", scriptEnvironment1);
                String trimLogFileName = scriptEnvironment1.getTrimLogFileName();
                this.checkChangeLogFileClash(text4, trimLogFileName, "trim log", scriptEnvironment1);
                String changeLogEncoding = AbstractChangeLog.getChangeLogEncoding();
                if (changeLogEncoding != null) {
                    obfuscateOptions1.h = new PrintWriter(new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file1), changeLogEncoding), 2048));
                    obfuscateOptions1.v = changeLogEncoding;
                } else {
                    OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file1), "UTF-8");
                    obfuscateOptions1.h = new PrintWriter(new BufferedWriter(outputStreamWriter, 2048));
                    obfuscateOptions1.v = "UTF-8";
                }
            } catch (IOException iOException) {
                scriptEnvironment1.logFatalError(
                        "Change log file \""
                                + file1.getAbsolutePath()
                                + "\" could not be opened in \""
                                + this.getStatementName()
                                + "\" statement at line "
                                + this.getStatementLine()
                                + " : "
                                + iOException
                                + " : (2)"
                );
            }
        } else {
            obfuscateOptions1.f = null;
        }
    }
}
