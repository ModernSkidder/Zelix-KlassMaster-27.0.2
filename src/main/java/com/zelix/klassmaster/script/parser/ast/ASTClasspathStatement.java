package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.LogMessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.SystemEnvironmentConstants;
import com.zelix.klassmaster.util.ZKMStringUtils;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class ASTClasspathStatement extends SummarizingStatementNode {
    public static char pathSeparator = File.pathSeparatorChar;
    public Integer multiReleaseVersion;
    public List classpathEntries = new ArrayList();

    public ASTClasspathStatement() {
        super(53);
    }

    @Override
    public final void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int count = this.jjtGetNumChildren();
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode = this.jjtGetChild(i);
            if (zkmScriptNode instanceof ASTIntegerLiteral) {
                String value = ((ASTIntegerLiteral) zkmScriptNode).getValue();
                if (i == 0) {
                    try {
                        int bf = Integer.parseInt(value);
                        if (bf < 9) {
                            scriptEnvironment1.logFatalError(
                                    "'"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " has a multi-release version integer '"
                                            + value
                                            + "' which is not 9 or greater."
                            );
                        } else {
                            this.multiReleaseVersion = bf;
                        }
                    } catch (NumberFormatException numberFormatException) {
                        scriptEnvironment1.logFatalError(
                                "'"
                                        + this.getStatementName()
                                        + "' statement at line "
                                        + this.getStatementLine()
                                        + " has an invalid multi-release version integer : '"
                                        + value
                                        + "'d."
                        );
                    }
                } else {
                    scriptEnvironment1.logFatalError(
                            "'"
                                    + this.getStatementName()
                                    + "' statement at line "
                                    + this.getStatementLine()
                                    + " had a multi-release version integer '"
                                    + value
                                    + "' that was not the first parameter of the statement : "
                                    + i
                                    + "."
                    );
                }
            } else if (zkmScriptNode instanceof ZKMScriptASTStringLiteral) {
                ZKMScriptASTStringLiteral zkmScriptASTStringLiteral = (ZKMScriptASTStringLiteral) zkmScriptNode;
                String value2 = zkmScriptASTStringLiteral.getValue();
                if (this.classpathEntries.contains(value2)) {
                    scriptEnvironment1.logWarning(
                            "\""
                                    + value2
                                    + "\" appears more than once in \""
                                    + this.getStatementName()
                                    + "\" statement at line "
                                    + this.getStatementLine()
                                    + ". First occurrence will be used."
                    );
                } else {
                    this.classpathEntries.add(value2);
                }
            } else {
                scriptEnvironment1.logFatalError(
                        this.getClass().getName() + " had " + zkmScriptNode.getClass().getName() + " as child " + i + " at line " + this.getStatementLine() + "."
                );
            }
        }

        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer2, Object integer3,
            Object integer4) throws ZKMException, IOException {
        int bc = (Integer) integer3;
        int value = (Integer) integer4;
        int value2 = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        LogMessageReporter logMessageReporter = new LogMessageReporter(scriptEnvironment1, ZKMScriptSimpleNode.getTimestampPrefix().length());
        ZKMClasspath zkmClasspath = scriptEnvironment1.getClasspathForVersion(this.multiReleaseVersion);
        StringBuilder stringBuilder = new StringBuilder();
        int bd = 0;
        int bf = 0;

        for (List list1 = this.classpathEntries; bf < list1.size(); list1 = this.classpathEntries) {
            String text = (String) this.classpathEntries.get(bd);
            if (stringBuilder.length() > 0 && stringBuilder.charAt(stringBuilder.length() - 1) != pathSeparator) {
                stringBuilder.append(pathSeparator);
            }

            stringBuilder.append(text);
            bf = ++bd;
        }

        String text2 = stringBuilder.toString();
        String text3 = ZKMScriptSimpleNode.getTimestampPrefix()
                + " Setting classpath"
                + (this.multiReleaseVersion == null ? "" : " for multi-release version " + this.multiReleaseVersion);
        System.out.println(text3 + "...");
        ObservableHolder observableHolder = new ObservableHolder();
        ObservableHolder observableHolder1 = new ObservableHolder();
        boolean flag = ZKMClasspath.validateClasspath(text2, scriptEnvironment1.getDefaultDirectory(), observableHolder, logMessageReporter, observableHolder1);
        String classpath2 = (String) observableHolder.getValue();
        if (!flag) {
            scriptEnvironment1.logError(
                    "Invalid classpath in \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + " : "
                            + (String) observableHolder1.getValue()
            );
            PrintStream printStream = System.err;
            StringBuilder stringBuilder1 = new StringBuilder();
            int bg = ZKMScriptSimpleNode.getTimestampPrefix().length() + 1;
            Integer integer = 32;
            printStream.println(stringBuilder1.append(ZKMStringUtils.repeatChar(bg, integer)).append("Error detected while setting classpath.").toString());
        }

        String classpath3 = zkmClasspath.getClasspath();
        zkmClasspath.setClasspath(classpath2);
        ObservableHolder observableHolder2 = new ObservableHolder();
        ObservableHolder observableHolder3 = new ObservableHolder();
        if (zkmClasspath.locateRuntimeClasses(observableHolder3, observableHolder2)) {
            if (!observableHolder3.isValueNull()) {
                printWriter.println(
                        ZKMScriptSimpleNode.getTimestampPrefix() + " Using \"" + (String) observableHolder3.getValue() + "\" as path to java.lang.Object (E)"
                );
            } else if (!observableHolder2.isValueNull()) {
                printWriter.println(
                        ZKMScriptSimpleNode.getTimestampPrefix() + " Using \"" + (String) observableHolder2.getValue() + "\" as path to java.lang.Object (F)"
                );
            }
        }

        String classpath4 = zkmClasspath.getClasspath();
        printWriter.println(text3 + " to \"" + ZKMClasspath.describeClasspath(classpath4) + "\"");
        observableHolder3.clearValue();
        observableHolder2.clearValue();
        ASTClasspathStatement classpathStatement1;
        ScriptEnvironment scriptEnvironment2;
        int be;
        int bh;
        int bi;
        String text4;
        if (!zkmClasspath.locateRuntimeClasses(observableHolder3, observableHolder2)) {
            scriptEnvironment1.logFatalError(
                    "Could not find java.lang.Object : '"
                            + classpath4
                            + "' : "
                            + "java.home"
                            + "='"
                            + SystemEnvironmentConstants.JAVA_HOME
                            + "' '"
                            + SystemEnvironmentConstants.JAVA_VM_VENDOR
                            + "' '"
                            + SystemEnvironmentConstants.JAVA_VM_VERSION
                            + "' '"
                            + SystemEnvironmentConstants.OS_NAME
                            + "' '"
                            + SystemEnvironmentConstants.OS_VERSION
                            + "'"
            );
            classpathStatement1 = this;
            scriptEnvironment2 = scriptEnvironment1;
            be = value2;
            bh = bc;
            bi = value;
            text4 = "while executing";
        } else if (!observableHolder2.isValueNull()) {
            String text5 = (String) observableHolder2.getValue();
            printWriter.println("\tAdding '" + text5 + "' to classpath. Must be able to find java.lang.Object.");
            classpathStatement1 = this;
            scriptEnvironment2 = scriptEnvironment1;
            be = value2;
            bh = bc;
            bi = value;
            text4 = "while executing";
        } else {
            classpathStatement1 = this;
            scriptEnvironment2 = scriptEnvironment1;
            be = value2;
            bh = bc;
            bi = value;
            text4 = "while executing";
        }

        classpathStatement1.printMessageSummary(scriptEnvironment2, be, bh, bi, text4);
        if (scriptEnvironment1.isVerbose()) {
            printWriter.println(
                    "\tChanging classpath" + (this.multiReleaseVersion == null ? "" : " for multi-release version " + this.multiReleaseVersion) + "..."
            );
            printWriter.println("\tfrom\t\"" + classpath3 + "\"");
            printWriter.println("\tto\t\"" + zkmClasspath.getClasspathDescription() + "\"");
        }
    }

    @Override
    public String getStatementName() {
        return "classpath";
    }
}
