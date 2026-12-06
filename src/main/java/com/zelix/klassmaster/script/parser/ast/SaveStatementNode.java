package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.InputFileLocation;
import com.zelix.klassmaster.archive.JadFile;
import com.zelix.klassmaster.archive.SourceArchive;
import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.classfile.insn.BasicBlock;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.LogMessageReporter;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.util.DialogCallback;
import com.zelix.klassmaster.util.NoOpCallback;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;

public abstract class SaveStatementNode extends LiteralParamStatementNode {
    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private static void staticInit() {}

    public boolean isDeleteXmlComments() {
        boolean flag = false;
        String text = (String) super.namedValues.get("deleteXMLComments");
        if (text != null && text.equals("true")) {
            flag = true;
        }

        return flag;
    }

    public boolean isDeleteEmptyDirectories() {
        boolean flag = false;
        String text = (String) super.namedValues.get("deleteEmptyDirectories");
        if (text != null && text.equals("true")) {
            flag = true;
        }

        return flag;
    }

    public int getArchiveCompression() {
        byte value = 3;
        String text = (String) super.namedValues.get("archiveCompression");
        if (text != null) {
            if (text.equals("all")) {
                value = 1;
            } else if (text.equals("none")) {
                value = 2;
            }
        }

        return value;
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer, Object integer2,
            Object integer3) throws ZKMException, IOException {
        int bc = (Integer) integer;
        int value = (Integer) integer3;
        int value2 = (Integer) integer2;
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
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
                            + " with unuseable classes : "
                            + classRepository1.getOpenErrorMessage()
            );
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        SourceArchive[] sourceArchives1 = classRepository1.getSourceArchives();
        HashMap hashMap = ZKMUtils.createHashMap();

        for (SourceArchive sourceArchive1 : sourceArchives1) {
            String fileName = sourceArchive1.getFileName();
            Object context = hashMap.put(fileName, sourceArchive1);
            if (context != null) {
                hashSet.add(fileName);
            }
        }

        HashMap hashMap4 = classRepository1.getJadFileArchives();
        HashMap hashMap5 = ZKMUtils.createHashMap();
        Iterator iterator1 = hashMap4.keySet().iterator();

        while (iterator1.hasNext()) {
            JadFile jadFile1 = (JadFile) iterator1.next();
            String lastPathComponent = ZKMFileUtils.getLastPathComponent(jadFile1.getJadFilePath());
            Object context2 = hashMap5.put(lastPathComponent, jadFile1);
            if (context2 != null) {
                hashSet.add(lastPathComponent);
            }
        }

        InputFileLocation[] inputFileLocations = classRepository1.getXmlFileLocations();
        HashMap hashMap6 = ZKMUtils.createHashMap();

        for (InputFileLocation inputFileLocation : inputFileLocations) {
            String lastPathComponent2 = ZKMFileUtils.getLastPathComponent(inputFileLocation.getQualifiedName());
            Object context3 = hashMap6.put(lastPathComponent2, inputFileLocation);
            if (context3 != null) {
                hashSet.add(lastPathComponent2);
            }
        }

        InputFileLocation[] inputFileLocations1 = classRepository1.getYamlFileLocations();
        HashMap hashMap7 = ZKMUtils.createHashMap();

        for (InputFileLocation inputFileLocation1 : inputFileLocations1) {
            String lastPathComponent3 = ZKMFileUtils.getLastPathComponent(inputFileLocation1.getQualifiedName());
            Object context4 = hashMap7.put(lastPathComponent3, inputFileLocation1);
            if (context4 != null) {
                hashSet.add(lastPathComponent3);
            }
        }

        InputFileLocation[] inputFileLocations2 = classRepository1.getPropertiesFileLocations();
        HashMap hashMap8 = ZKMUtils.createHashMap();

        for (InputFileLocation inputFileLocation2 : inputFileLocations2) {
            String lastPathComponent4 = ZKMFileUtils.getLastPathComponent(inputFileLocation2.getQualifiedName());
            Object context5 = hashMap8.put(lastPathComponent4, inputFileLocation2);
            if (context5 != null) {
                hashSet.add(lastPathComponent4);
            }
        }

        HashMap hashMap1;
        HashMap hashMap2;
        HashMap hashMap3;
        PrintWriter printWriter;
        LogMessageReporter logMessageReporter;
        NoOpCallback noOpCallback;
        File file4;
        HashMap hashMap9;
        HashMap hashMap10;
        label214:
        {
            SaveStatementNode saveStatementNode1;
            List list1;
            label251:
            {
                printWriter = scriptEnvironment1.getLogWriter();
                logMessageReporter = new LogMessageReporter(scriptEnvironment1, ZKMScriptSimpleNode.getTimestampPrefix().length());
                noOpCallback = NoOpCallback.getInstance();
                file4 = null;
                hashMap9 = ZKMUtils.createHashMap();
                hashMap10 = ZKMUtils.createHashMap();
                hashMap1 = ZKMUtils.createHashMap();
                hashMap2 = ZKMUtils.createHashMap();
                hashMap3 = ZKMUtils.createHashMap();
                if (super.literalValues.size() == 1 && ZKMFileUtils.looksLikeArchiveName((String) super.literalValues.get(0))) {
                    if (sourceArchives1.length + inputFileLocations.length > 1) {
                        saveStatementNode1 = this;
                        list1 = super.literalValues;
                        break label251;
                    }

                    if (scriptEnvironment1.isLooseClassFilesLoaded()) {
                        saveStatementNode1 = this;
                        list1 = super.literalValues;
                        break label251;
                    }
                }

                Iterator iterator = super.literalValues.iterator();

                while (true) {
                    if (!iterator.hasNext()) {
                        break label214;
                    }

                    String text = (String) iterator.next();
                    if (text.trim().length() == 0) {
                        scriptEnvironment1.logFatalError(
                                "Missing base save directory or archive name in '" + this.getStatementName() + "' statement at line " + this.getStatementLine() + "."
                        );
                    }

                    File file1 = this.resolveSavePath(text, scriptEnvironment1.getDefaultDirectory());
                    String lastPathComponent5 = ZKMFileUtils.getLastPathComponent(text);
                    if (hashMap.containsKey(lastPathComponent5)) {
                        File file2 = ((java.io.File) (hashMap9.put(hashMap.get(lastPathComponent5), file1)));
                        if (file2 != null) {
                            hashMap9.put(hashMap.get(lastPathComponent5), file2);
                            scriptEnvironment1.logWarning(
                                    "'"
                                            + lastPathComponent5
                                            + "' appears more than once in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + text
                                            + "' ignored."
                            );
                        }

                        if (hashSet.contains(lastPathComponent5)) {
                            scriptEnvironment1.logFatalError(
                                    "Ambiguous save file reference in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + lastPathComponent5
                                            + "' appears more than once in 'open' statement. Cannot resolve save reference. (A)"
                            );
                        }
                    } else if (hashMap5.containsKey(lastPathComponent5)) {
                        File file6 = ((java.io.File) (hashMap10.put(hashMap5.get(lastPathComponent5), file1)));
                        if (file6 != null) {
                            hashMap10.put(hashMap5.get(lastPathComponent5), file6);
                            scriptEnvironment1.logWarning(
                                    "'"
                                            + lastPathComponent5
                                            + "' appears more than once in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + text
                                            + "' ignored."
                            );
                        }

                        if (hashSet.contains(lastPathComponent5)) {
                            scriptEnvironment1.logFatalError(
                                    "Ambiguous save file reference in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + lastPathComponent5
                                            + "' appears more than once in 'open' statement. Cannot resolve save reference. (B)"
                            );
                        }
                    } else if (hashMap6.containsKey(lastPathComponent5)) {
                        File file7 = ((java.io.File) (hashMap1.put(hashMap6.get(lastPathComponent5), file1)));
                        if (file7 != null) {
                            hashMap1.put(hashMap6.get(lastPathComponent5), file7);
                            scriptEnvironment1.logWarning(
                                    "'"
                                            + lastPathComponent5
                                            + "' appears more than once in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + text
                                            + "' ignored."
                            );
                        }

                        if (hashSet.contains(lastPathComponent5)) {
                            scriptEnvironment1.logFatalError(
                                    "Ambiguous save file reference in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + lastPathComponent5
                                            + "' appears more than once in 'open' statement. Cannot resolve save reference. (C)"
                            );
                        }
                    } else if (hashMap7.containsKey(lastPathComponent5)) {
                        File file8 = ((java.io.File) (hashMap2.put(hashMap7.get(lastPathComponent5), file1)));
                        if (file8 != null) {
                            hashMap2.put(hashMap7.get(lastPathComponent5), file8);
                            scriptEnvironment1.logWarning(
                                    "'"
                                            + lastPathComponent5
                                            + "' appears more than once in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + text
                                            + "' ignored."
                            );
                        }

                        if (hashSet.contains(lastPathComponent5)) {
                            scriptEnvironment1.logFatalError(
                                    "Ambiguous save file reference in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + lastPathComponent5
                                            + "' appears more than once in 'open' statement. Cannot resolve save reference. (D)"
                            );
                        }
                    } else if (hashMap8.containsKey(lastPathComponent5)) {
                        File file9 = ((java.io.File) (hashMap3.put(hashMap8.get(lastPathComponent5), file1)));
                        if (file9 != null) {
                            hashMap3.put(hashMap8.get(lastPathComponent5), file9);
                            scriptEnvironment1.logWarning(
                                    "'"
                                            + lastPathComponent5
                                            + "' appears more than once in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + text
                                            + "' ignored."
                            );
                        }

                        if (hashSet.contains(lastPathComponent5)) {
                            scriptEnvironment1.logFatalError(
                                    "Ambiguous save file reference in '"
                                            + this.getStatementName()
                                            + "' statement at line "
                                            + this.getStatementLine()
                                            + " : '"
                                            + lastPathComponent5
                                            + "' appears more than once in 'open' statement. Cannot resolve save reference. (E)"
                            );
                        }
                    } else if (file4 == null) {
                        file4 = file1;
                    } else if (ZKMFileUtils.looksLikeArchiveName(file1.getName())) {
                        scriptEnvironment1.logWarning(
                                " '"
                                        + this.getStatementName()
                                        + "' statement at line "
                                        + this.getStatementLine()
                                        + " specifies a redundant path : '"
                                        + text
                                        + "' ignored."
                        );
                    } else {
                        scriptEnvironment1.logWarning(
                                " '"
                                        + this.getStatementName()
                                        + "' statement at line "
                                        + this.getStatementLine()
                                        + " specifies more than one base save directory or archive : '"
                                        + text
                                        + "' ignored."
                        );
                    }
                }
            }

            file4 = saveStatementNode1.resolveSavePath((String) list1.get(0), scriptEnvironment1.getDefaultDirectory());
        }

        if (file4 == null) {
            if (hashMap.size() > hashMap9.size()) {
                scriptEnvironment1.logFatalError(
                        " '"
                                + this.getStatementName()
                                + "' statement at line "
                                + this.getStatementLine()
                                + " doesn't specify a base save directory or archive name yet not all archives given a specific save path."
                );
            }

            if (hashMap5.size() > hashMap10.size()) {
                scriptEnvironment1.logFatalError(
                        " '"
                                + this.getStatementName()
                                + "' statement at line "
                                + this.getStatementLine()
                                + " doesn't specify a base save directory or archive name yet not all JAD files given a specific save path."
                );
            }

            if (hashMap6.size() > hashMap1.size()) {
                scriptEnvironment1.logFatalError(
                        " '"
                                + this.getStatementName()
                                + "' statement at line "
                                + this.getStatementLine()
                                + " doesn't specify a base save directory or archive name yet not all opened XML files given a specific save path."
                );
            }

            if (scriptEnvironment1.isLooseClassFilesLoaded()) {
                scriptEnvironment1.logFatalError(
                        " '"
                                + this.getStatementName()
                                + "' statement at line "
                                + this.getStatementLine()
                                + " doesn't specify a base save directory or archive name yet classes have been opened from the file system."
                );
            }
        }

        StringBuilder stringBuilder = new StringBuilder("");
        Iterator iterator2 = hashMap9.entrySet().iterator();

        while (iterator2.hasNext()) {
            Entry entry;
            entry = (Entry) iterator2.next();
            label196:
            if (iterator2.hasNext()) {
                StringBuilder stringBuilder1;
                String text2;
                if (file4 == null) {
                    if (stringBuilder.length() == 0) {
                        stringBuilder.append("\"");
                        break label196;
                    }

                    stringBuilder1 = stringBuilder;
                    text2 = ", \"";
                } else {
                    stringBuilder1 = stringBuilder;
                    text2 = ", \"";
                }

                stringBuilder1.append(text2);
            } else {
                stringBuilder.append(" and \"");
            }

            File file5 = (File) entry.getValue();
            stringBuilder.append(file5.getAbsolutePath());
            stringBuilder.append("\"");
            this.ensureDirectoryExists(file5.getParentFile(), scriptEnvironment1, printWriter);
        }

        Iterator iterator3 = hashMap10.entrySet().iterator();

        while (iterator3.hasNext()) {
            Entry entry1 = (Entry) iterator3.next();
            File file10 = (File) entry1.getValue();
            this.ensureDirectoryExists(file10.getParentFile(), scriptEnvironment1, printWriter);
        }

        Iterator iterator4 = hashMap1.entrySet().iterator();

        while (iterator4.hasNext()) {
            Entry entry2 = (Entry) iterator4.next();
            File file3 = (File) entry2.getValue();
            this.ensureDirectoryExists(file3.getParentFile(), scriptEnvironment1, printWriter);
        }

        printWriter.println(
                ZKMScriptSimpleNode.getTimestampPrefix()
                        + " Saving "
                        + classRepository1.getTotalClassCount()
                        + " classes in "
                        + (file4 == null ? "" : "\"" + file4.getAbsolutePath() + "\"")
                        + stringBuilder.toString()
                        + (BasicBlock.getIntegrityState() == -1 ? ' ' : "")
        );
        System.out.println(ZKMScriptSimpleNode.getTimestampPrefix() + " Saving " + classRepository1.getTotalClassCount() + " classes...");
        if (file4 == null) {
            file4 = scriptEnvironment1.getDefaultDirectory();
        }

        if (!ZKMFileUtils.looksLikeArchiveName(file4.getName())) {
            this.ensureDirectoryExists(file4, scriptEnvironment1, printWriter);
        } else if (file4.getParentFile() != null) {
            this.ensureDirectoryExists(file4.getParentFile(), scriptEnvironment1, printWriter);
        }

        classRepository1.setArchiveSaveFiles(hashMap9);
        classRepository1.setJadSaveFiles(hashMap10);
        classRepository1.setXmlSaveFiles(hashMap1);
        classRepository1.setYamlSaveFiles(hashMap2);
        classRepository1.setPropertiesSaveFiles(hashMap3);
        this.saveClasses(classRepository1, file4, logMessageReporter, scriptEnvironment1, noOpCallback);
        this.printMessageSummary(scriptEnvironment1, bc, value2, value, "while executing");
    }

    public String getLastModifiedTime() {
        return (String) super.namedValues.get("lastModifiedTime");
    }

    public abstract void saveClasses(ClassRepository classRepository1, File file1, MessageReporter messageReporter1,
            ScriptEnvironment scriptEnvironment1, DialogCallback dialogCallback1) throws ZKMException, IOException;

    public void ensureDirectoryExists(File file1, ScriptEnvironment scriptEnvironment1, PrintWriter printWriter) {
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                scriptEnvironment1.logFatalError(
                        "Could not create directory \""
                                + file1.getAbsolutePath()
                                + "\" in \""
                                + this.getStatementName()
                                + "\" statement at line "
                                + this.getStatementLine()
                                + "."
                );
            } else if (scriptEnvironment1.isVerbose()) {
                printWriter.println("\tCreated directory " + file1.getAbsolutePath() + "\"");
            }
        }
    }

    public File resolveSavePath(String text, File file1) {
        String text2 = ZKMFileUtils.normalizeSeparators(text.trim());
        File file2;
        if (ZKMFileUtils.isRelativePath(text2)) {
            if (text2.equals(".")) {
                file2 = file1;
            } else {
                file2 = new File(file1, text2);
            }
        } else {
            file2 = new File(text2);
        }

        return file2;
    }
}
