package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.DirectoryFileLister;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.config.TrimOptions;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.DedupPrintWriter;
import com.zelix.klassmaster.log.LogMessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.ui.OperationStatusCallback;
import com.zelix.klassmaster.util.NoOpCallback;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ASTTrimStatement extends KeyValueStatementNode {
    public ASTTrimStatement() {
        super(55);
    }

    public void applyDeleteExceptionAttributes(TrimOptions trimOptions1) {
        trimOptions1.e = false;
        List list1 = super.parameterValues.getValues("deleteExceptionAttributes");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("true")) {
                trimOptions1.e = true;
            }
        }
    }

    public void applyDeleteUnknownAttributes(TrimOptions trimOptions1) {
        trimOptions1.c = false;
        List list1 = super.parameterValues.getValues("deleteUnknownAttributes");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("true")) {
                trimOptions1.c = true;
            }
        }
    }

    public void applyDeleteDeprecatedAttributes(TrimOptions trimOptions1) {
        trimOptions1.b = true;
        List list1 = super.parameterValues.getValues("deleteDeprecatedAttributes");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("false")) {
                trimOptions1.b = false;
            }
        }
    }

    @Override
    public String getStatementName() {
        return "trim";
    }

    public void applyDeleteAnnotationAttributes(TrimOptions trimOptions1) {
        trimOptions1.d = false;
        List list1 = super.parameterValues.getValues("deleteAnnotationAttributes");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("true")) {
                trimOptions1.d = true;
            }
        }
    }

    public void applyDeleteDebugExtensionAttributes(TrimOptions trimOptions1) {
        trimOptions1.f = true;
        List list1 = super.parameterValues.getValues("deleteDebugExtensionAttributes");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("false")) {
                trimOptions1.f = false;
            }
        }
    }

    public String getProgressVerb() {
        return "Trimming";
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int value = (Integer) integer;
        int bc = (Integer) integer3;
        int value2 = (Integer) integer2;
        int seriousErrorCount = scriptEnvironment1.getSeriousErrorCount();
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
        DedupPrintWriter dedupPrintWriter = null;

        try {
            File file1 = new File(scriptEnvironment1.getTrimLogFileName());
            File file2 = file1.getParentFile();
            if (!file2.exists()) {
                DirectoryFileLister.ensureDirectoryExists(file2.getAbsolutePath());
            }

            FileWriter fileWriter = new FileWriter(file1);
            dedupPrintWriter = new DedupPrintWriter(fileWriter);
        } catch (IOException iOException) {
            logMessageReporter.reportError("ERROR:", "Couldn't open " + scriptEnvironment1.getTrimLogFileName() + " : " + iOException.getClass().getName());
        }

        String message = ZKMScriptSimpleNode.getTimestampPrefix() + " " + this.getProgressVerb() + "...";
        printWriter.println(message);
        System.out.println(message);
        TrimOptions trimOptions1 = new TrimOptions();
        this.applyDeleteSourceFileAttributes(trimOptions1);
        this.applyDeleteDeprecatedAttributes(trimOptions1);
        this.applyDeleteAnnotationAttributes(trimOptions1);
        this.applyDeleteUnknownAttributes(trimOptions1);
        this.applyDeleteExceptionAttributes(trimOptions1);
        this.applyDeleteDebugExtensionAttributes(trimOptions1);
        if (scriptEnvironment1.isVerbose()) {
            printWriter.println("\tdeleteSourceFileAttributes=" + trimOptions1.a);
            printWriter.println("\tdeleteDeprecatedAttributes=" + trimOptions1.b);
            printWriter.println("\tdeleteAnnotationAttributes=" + trimOptions1.d);
            printWriter.println("\tdeleteUnknownAttributes=" + trimOptions1.c);
            printWriter.println("\tdeleteExceptionAttributes=" + trimOptions1.e);
            printWriter.println("\tdeleteDebugExtensionAttributes=" + trimOptions1.f);
        }

        List list1 = scriptEnvironment1.getTrimExcludeStatements();
        List list2 = scriptEnvironment1.getTrimUnexcludeStatements();
        List list3 = scriptEnvironment1.getExistingSerializedClassesStatements();
        List list4 = scriptEnvironment1.getFixedClassesStatements();
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        classRepository1.trim(
                trimOptions1, list1, list2, list3, list4, dedupPrintWriter, logMessageReporter, noOpCallback, (OperationStatusCallback) null, scriptEnvironment2
        );
        ASTTrimStatement trimStatement1;
        ScriptEnvironment scriptEnvironment3;
        int be;
        int bf;
        int bg;
        String text;
        if (dedupPrintWriter != null) {
            dedupPrintWriter.close();
            trimStatement1 = this;
            scriptEnvironment3 = scriptEnvironment1;
            be = value;
            bf = value2;
            bg = bc;
            text = "while executing";
        } else {
            trimStatement1 = this;
            scriptEnvironment3 = scriptEnvironment1;
            be = value;
            bf = value2;
            bg = bc;
            text = "while executing";
        }

        trimStatement1.printMessageSummary(scriptEnvironment3, be, bf, bg, text);
        if (scriptEnvironment1.getSeriousErrorCount() > seriousErrorCount) {
            logMessageReporter.reportFatalErrorWithDetail(
                    "FATAL ERROR:", "Serious Errors detected during " + this.getStatementName(), scriptEnvironment1.getSeriousErrorsText()
            );
        }
    }

    public void applyDeleteSourceFileAttributes(TrimOptions trimOptions1) {
        trimOptions1.a = false;
        List list1 = super.parameterValues.getValues("deleteSourceFileAttributes");
        if (list1 != null && list1.size() > 0) {
            String text = (String) list1.get(0);
            if (text != null && text.equals("true")) {
                trimOptions1.a = true;
            }
        }
    }
}
