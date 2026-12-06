package com.zelix.klassmaster.script.parser.ast;

import com.zelix.klassmaster.archive.*;
import com.zelix.klassmaster.classfile.hierarchy.ClassRepository;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.DedupPrintWriter;
import com.zelix.klassmaster.log.LogMessageReporter;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.script.parser.ZKMScriptNode;
import com.zelix.klassmaster.script.parser.ZKMScriptSimpleNode;
import com.zelix.klassmaster.ui.OperationStatusCallback;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.Map.Entry;

public class ASTLoadStatement extends SummarizingStatementNode {
    public List openPathEntries;
    public List nestedUnskipPaths;
    public List unskipPaths;
    public List nestedSkipPaths;
    public List skipPaths;
    public boolean openNestedArchives = true;

    public ASTLoadStatement() {
        super(2);
    }

    public void verifySha256(File file1, String text, ScriptEnvironment scriptEnvironment1) {
        try {
            Sha256Digester sha256Digester = new Sha256Digester(file1.getAbsolutePath());
            String text2 = sha256Digester.getHexDigest().toLowerCase();
            if (!text.equals(text2)) {
                scriptEnvironment1.logFatalError(
                        "File '" + file1.getAbsolutePath() + "' was expected to have the SHA256 hash '" + text + "' but its actual hash is '" + text2 + "'"
                );
            }
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            scriptEnvironment1.logFatalError("'" + file1.getAbsolutePath() + "' couldn't be analyzed : '" + noSuchAlgorithmException + "' (3)");
        } catch (IOException iOException) {
            scriptEnvironment1.logFatalError("'" + file1.getAbsolutePath() + "' couldn't be analyzed : '" + iOException + "' (4)");
        }
    }

    public void printOpenedFiles(InputFileLocation[] inputFileLocations, String message, PrintWriter printWriter) {
        if (inputFileLocations != null && inputFileLocations.length > 0) {
            printWriter.println(message);

            for (InputFileLocation inputFileLocation : inputFileLocations) {
                printWriter.println("\t" + inputFileLocation.getQualifiedName() + " opened");
            }
        }
    }

    @Override
    public String getStatementName() {
        return "open";
    }

    public void expandPathPattern(String text, Map map1, ArchiveSkipMode archiveSkipMode,
            ScriptEnvironment scriptEnvironment1) throws ZKMException, IOException {
        String text2 = ZKMFileUtils.normalizeSeparators(text);
        File file1;
        if (ZKMFileUtils.isRelativePath(text2)) {
            file1 = new File(scriptEnvironment1.getDefaultDirectory(), text2);
        } else {
            file1 = new File(text2);
        }

        if (file1.exists()) {
            map1.put(file1.getAbsolutePath(), text2);
        } else if (text2.indexOf("*") > -1
                && (
                ZKMFileUtils.looksLikeArchiveName(text2)
                        || ZKMFileUtils.isXmlFileName(text2)
                        || ZKMFileUtils.isYamlFileName(text2)
                        || ZKMFileUtils.isPropertiesFileName(text2)
                        || text2.toLowerCase().endsWith(".class")
        )) {
            ObservableHolder observableHolder = new ObservableHolder();
            List list2 = ZKMFileUtils.expandFilePath(text2, scriptEnvironment1.getDefaultDirectory(), observableHolder);
            if (!observableHolder.isValueNull()) {
                scriptEnvironment1.logWarning(
                        (String) observableHolder.getValue()
                                + " : Specified path was "
                                + archiveSkipMode.getPrefix()
                                + "\""
                                + text
                                + "\". Default directory was '"
                                + scriptEnvironment1.getDefaultDirectory()
                                + "'"
                );
            }

            if (list2.size() > 0) {
                Iterator iterator = list2.iterator();

                while (iterator.hasNext()) {
                    String text3 = (String) iterator.next();
                    map1.put(text3, text2);
                }
            } else {
                scriptEnvironment1.logWarning(
                        "No paths matched "
                                + archiveSkipMode.getPrefix()
                                + "\""
                                + text
                                + "\". Default directory was '"
                                + scriptEnvironment1.getDefaultDirectory()
                                + "'"
                );
            }
        } else if (text2.endsWith("*")) {
            String text4 = text2.substring(0, text2.length() - 1);
            if (ZKMFileUtils.isRelativePath(text4)) {
                file1 = new File(scriptEnvironment1.getDefaultDirectory(), text4);
            } else {
                file1 = new File(text4);
            }

            if (file1.exists() && file1.isDirectory()) {
                map1.put(file1.getAbsolutePath(), text2);
                DirectoryFileLister directoryFileLister = new DirectoryFileLister(file1);
                List list1 = directoryFileLister.listSubdirectories();
                int count = list1.size();

                for (int i = 0; i < count; i++) {
                    String text5 = (String) list1.get(i);
                    map1.put(text5, text2);
                }
            } else if (file1.exists()) {
                scriptEnvironment1.logFatalError("\"" + file1.getAbsolutePath() + "\" is not a directory");
            } else {
                scriptEnvironment1.logFatalError(
                        "\""
                                + file1.getAbsolutePath()
                                + "\" does not exist"
                                + (text2.endsWith("**") ? ". '**' not supported." : "")
                                + " Specified path was '"
                                + text
                                + "' Default directory was '"
                                + scriptEnvironment1.getDefaultDirectory()
                                + "'. (1)"
                );
            }
        } else {
            switch (ArchiveSkipModeSwitchMap.SKIP_MODE_SWITCH_MAP[archiveSkipMode.ordinal()]) {
                case 1:
                    scriptEnvironment1.logFatalError(
                            "\""
                                    + file1.getAbsolutePath()
                                    + "\" does not exist. Specified path was '"
                                    + text
                                    + "' Default directory was '"
                                    + scriptEnvironment1.getDefaultDirectory()
                                    + "'. (2)"
                    );
                    break;
                case 2:
                case 3:
                    scriptEnvironment1.logWarning(
                            "\""
                                    + file1.getAbsolutePath()
                                    + "\" does not exist. Specified path was "
                                    + archiveSkipMode.getPrefix()
                                    + "\""
                                    + text
                                    + "\". Default directory was '"
                                    + scriptEnvironment1.getDefaultDirectory()
                                    + "'. (2)"
                    );
            }
        }
    }

    public InputFileLocation[] collectInputLocations(Map map1, ArrayList arrayList, ArrayList arrayList1, List list1,
            List list2, Set set1, Set set2, Set set3, Set set4, Set set5, Set set6, Set set7, Set set8,
            ZipOutputTarget zipOutputTarget, Set set9, ScriptEnvironment scriptEnvironment1,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator iterator = this.openPathEntries.iterator();

        while (iterator.hasNext()) {
            OpenPathEntry openPathEntry = (OpenPathEntry) iterator.next();
            openPathEntry.getFilter();
            LinkedHashMap linkedHashMap1 = new LinkedHashMap();
            this.expandPathPattern(openPathEntry.getPath(), linkedHashMap1, ArchiveSkipMode.TOP_LEVEL, scriptEnvironment1);
            Iterator iterator1 = linkedHashMap1.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry = (Entry) iterator1.next();
                linkedHashMap.put(entry.getKey(), openPathEntry);
            }
        }

        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        Iterator iterator2 = this.skipPaths.iterator();

        while (iterator2.hasNext()) {
            String text = (String) iterator2.next();
            this.expandPathPattern(text, linkedHashMap2, ArchiveSkipMode.SKIP, scriptEnvironment1);
        }

        LinkedHashMap linkedHashMap3 = new LinkedHashMap();
        Iterator iterator3 = this.unskipPaths.iterator();

        while (iterator3.hasNext()) {
            String text2 = (String) iterator3.next();
            this.expandPathPattern(text2, linkedHashMap3, ArchiveSkipMode.UNSKIP, scriptEnvironment1);
        }

        iterator3 = linkedHashMap.entrySet().iterator();

        while (iterator3.hasNext()) {
            Entry entry1 = (Entry) iterator3.next();
            String text3 = (String) entry1.getKey();
            File file1 = new File(text3);
            OpenPathEntry openPathEntry1 = (OpenPathEntry) entry1.getValue();
            ArchivePathFilter archivePathFilter = openPathEntry1.getFilter();
            if (!ZKMFileUtils.isKnownArchiveName(text3) && !file1.isDirectory() && !archivePathFilter.acceptsPath(text3)) {
                messageReporter1.reportInfo(
                        "INFO:", "Filtering out path '" + text3 + "' because it does not match specified filter '" + archivePathFilter.toFilterExpression() + "' (A)"
                );
            } else {
                boolean flag = false;
                if (linkedHashMap2.containsKey(text3)) {
                    messageReporter1.reportInfo("INFO:", "Skipping path '" + text3 + "' because of parameter -\"" + (String) linkedHashMap2.get(text3) + "\" (A)");
                    set1.add(text3);
                    if (linkedHashMap3.containsKey(text3)) {
                        messageReporter1.reportInfo(
                                "INFO:", "Unskipping path '" + text3 + "' because of parameter +\"" + (String) linkedHashMap3.get(text3) + "\" (A)"
                        );
                        set2.add(text3);
                    } else {
                        flag = true;
                    }
                }

                if (!flag) {
                    this.processInputPath(
                            text3,
                            file1,
                            openPathEntry1,
                            linkedHashSet,
                            arrayList,
                            arrayList1,
                            list1,
                            list2,
                            map1,
                            set1,
                            set2,
                            set3,
                            set4,
                            set5,
                            set6,
                            set7,
                            set8,
                            scriptEnvironment1,
                            zipOutputTarget,
                            set9,
                            messageReporter1
                    );
                }
            }
        }

        InputFileLocation[] inputFileLocations = new InputFileLocation[linkedHashSet.size()];
        InputFileLocation[] inputFileLocations1 = ((com.zelix.klassmaster.archive.InputFileLocation[]) (linkedHashSet.toArray(inputFileLocations)));
        if (!zipOutputTarget.isNotOpened()) {
            try {
                zipOutputTarget.close();
            } catch (IOException iOException) {
                messageReporter1.reportFatalError("FILE ERROR:", iOException.toString());
            }
        }

        return inputFileLocations1;
    }

    @Override
    public void executeStatement(Object scriptEnvironment, Object integer4, Object integer5,
            Object integer6) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        int warningCount = (Integer) integer5;
        int messageCount = (Integer) integer4;
        int bc = (Integer) integer6;
        ClassRepository classRepository1 = scriptEnvironment1.getClassRepository();
        PrintWriter printWriter = scriptEnvironment1.getLogWriter();
        LogMessageReporter logMessageReporter = new LogMessageReporter(scriptEnvironment1, ZKMScriptSimpleNode.getTimestampPrefix().length());
        NoOpCallback noOpCallback = NoOpCallback.getInstance();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ByteArrayOutputStream byteArrayOutputStream1 = new ByteArrayOutputStream();
        ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
        DedupPrintWriter dedupPrintWriter = new DedupPrintWriter(byteArrayOutputStream);
        PrintWriter printWriter1 = new PrintWriter(byteArrayOutputStream1);
        PrintWriter printWriter2 = new PrintWriter(byteArrayOutputStream2);
        String timestampPrefix = ZKMScriptSimpleNode.getTimestampPrefix();
        String message = timestampPrefix + " Opening classes...";
        printWriter.println(message);
        System.out.println(message);
        HashMap hashMap = ZKMUtils.createHashMap(27);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList1 = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        HashSet hashSet = ZKMUtils.createHashSet(13);
        HashSet hashSet1 = ZKMUtils.createHashSet(13);
        LinkedHashSet linkedHashSet = new LinkedHashSet(13);
        LinkedHashSet linkedHashSet1 = new LinkedHashSet(13);
        HashSet hashSet2 = ZKMUtils.createHashSet(13);
        HashSet hashSet3 = ZKMUtils.createHashSet(13);
        HashSet hashSet4 = ZKMUtils.createHashSet(13);
        HashSet hashSet5 = ZKMUtils.createHashSet(13);
        ZipOutputTarget zipOutputTarget = new ZipOutputTarget();
        HashSet hashSet6 = ZKMUtils.createHashSet(13);
        scriptEnvironment1.setLooseClassFilesLoaded(false);
        InputFileLocation[] inputFileLocations = this.collectInputLocations(
                hashMap,
                arrayList,
                arrayList1,
                arrayList2,
                arrayList3,
                hashSet,
                hashSet1,
                linkedHashSet,
                linkedHashSet1,
                hashSet2,
                hashSet3,
                hashSet4,
                hashSet5,
                zipOutputTarget,
                hashSet6,
                scriptEnvironment1,
                logMessageReporter
        );
        SourceArchive[] sourceArchives1 = new SourceArchive[hashMap.size()];
        int bd = 0;
        Iterator iterator = hashMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            sourceArchives1[bd++] = (SourceArchive) entry.getValue();
        }

        if (scriptEnvironment1.isVerbose()) {
            this.printInputLocations(inputFileLocations, printWriter);
        }

        InputFileLocation[] inputFileLocations3 = new InputFileLocation[arrayList.size()];
        arrayList.toArray(inputFileLocations3);
        InputFileLocation[] inputFileLocations4 = new InputFileLocation[arrayList1.size()];
        arrayList1.toArray(inputFileLocations4);
        InputFileLocation[] inputFileLocations1 = new InputFileLocation[arrayList2.size()];
        arrayList2.toArray(inputFileLocations1);
        InputFileLocation[] inputFileLocations2 = new InputFileLocation[arrayList3.size()];
        arrayList3.toArray(inputFileLocations2);
        this.warnUnmatchedSkipClauses(hashSet, hashSet1, logMessageReporter);
        ScriptEnvironment scriptEnvironment3;
        ASTLoadStatement loadStatement1;
        int bh;
        int bi;
        int bj;
        String text;
        if (scriptEnvironment1.isVerbose()) {
            this.printOpenedFiles(inputFileLocations3, timestampPrefix + " Opening JAD files from file system...", printWriter);
            this.printOpenedFiles(inputFileLocations4, timestampPrefix + " Opening XML files from file system...", printWriter);
            if (inputFileLocations1.length > 0) {
                this.printOpenedFiles(inputFileLocations1, timestampPrefix + " Opening YAML files from file system...", printWriter);
            }

            if (inputFileLocations2.length > 0) {
                this.printOpenedFiles(inputFileLocations2, timestampPrefix + " Opening PROPERTIES files from file system...", printWriter);
                loadStatement1 = this;
                scriptEnvironment3 = scriptEnvironment1;
                bh = messageCount;
                bi = warningCount;
                bj = bc;
                text = "in parse of";
            } else {
                loadStatement1 = this;
                scriptEnvironment3 = scriptEnvironment1;
                bh = messageCount;
                bi = warningCount;
                bj = bc;
                text = "in parse of";
            }
        } else {
            loadStatement1 = this;
            scriptEnvironment3 = scriptEnvironment1;
            bh = messageCount;
            bi = warningCount;
            bj = bc;
            text = "in parse of";
        }

        loadStatement1.printMessageSummary(scriptEnvironment3, bh, bi, bj, text);
        messageCount = scriptEnvironment1.getMessageCount();
        warningCount = scriptEnvironment1.getWarningCount();
        bc = scriptEnvironment1.getErrorCount();
        MutableInt mutableInt = new MutableInt(0);
        scriptEnvironment1.clearTrimExclusionMemberSets();
        scriptEnvironment1.setMicroEditionClassesPresent(false);
        String tempFilePath = zipOutputTarget.getTempFilePath();
        PrintWriter printWriter4 = printWriter2;
        MutableInt mutableInt1 = mutableInt;
        PrintWriter printWriter3 = printWriter1;
        DedupPrintWriter dedupPrintWriter1 = dedupPrintWriter;
        ScriptEnvironment scriptEnvironment2 = scriptEnvironment1;
        int be = classRepository1.openClasses(
                inputFileLocations,
                sourceArchives1,
                linkedHashSet,
                linkedHashSet1,
                hashSet2,
                hashSet3,
                hashSet4,
                hashSet5,
                tempFilePath,
                inputFileLocations3,
                inputFileLocations4,
                inputFileLocations1,
                inputFileLocations2,
                this.openNestedArchives,
                logMessageReporter,
                noOpCallback,
                (OperationStatusCallback) null,
                scriptEnvironment2,
                dedupPrintWriter1,
                printWriter3,
                mutableInt1,
                printWriter4
        );
        dedupPrintWriter.close();
        printWriter1.close();
        printWriter2.close();
        this.printMessageSummary(scriptEnvironment1, messageCount, warningCount, bc, "while executing");
        String message2 = byteArrayOutputStream1.toString();
        String message3 = byteArrayOutputStream.toString();
        String message4 = byteArrayOutputStream2.toString();
        PrintStream printStream = System.out;
        StringBuilder stringBuilder = new StringBuilder();
        bh = timestampPrefix.length() + 1;
        Integer integer = 32;
        printStream.println(
                stringBuilder.append(ZKMStringUtils.repeatChar(bh, integer)).append("Opened ").append(be).append(be > 1 ? " classes" : " class").toString()
        );
        if (message3.length() > 0) {
            int bf = ZKMStringUtils.countOccurrences(message3, HiddenOptionFlags.LINE_SEPARATOR);
            printWriter.println("Errors detected during open...");
            printWriter.println(message3);
            PrintStream printStream1 = System.err;
            StringBuilder stringBuilder1 = new StringBuilder();
            bh = timestampPrefix.length() + 1;
            Integer integer1 = 32;
            printStream1.println(
                    stringBuilder1.append(ZKMStringUtils.repeatChar(bh, integer1))
                            .append(bf)
                            .append(bf > 1 ? " errors" : " error")
                            .append(" detected during open!")
                            .toString()
            );
        }

        if (mutableInt.getValue() > 0) {
            if (HiddenOptionFlags.REFLECTION_WARNINGS) {
                int value = mutableInt.getValue();
                printWriter.println("API calls detected that may not be handled automatically...");
                printWriter.println(message2);
                PrintStream printStream2 = System.out;
                StringBuilder stringBuilder2 = new StringBuilder();
                bh = timestampPrefix.length() + 1;
                Integer integer2 = 32;
                printStream2.println(
                        stringBuilder2.append(ZKMStringUtils.repeatChar(bh, integer2))
                                .append(value)
                                .append(value > 1 ? " API warnings" : " warning")
                                .append(" detected during open.")
                                .toString()
                );
            } else {
                printWriter.println("API call warnings disabled.");
                PrintStream printStream3 = System.out;
                StringBuilder stringBuilder3 = new StringBuilder();
                bh = timestampPrefix.length() + 1;
                Integer integer3 = 32;
                printStream3.println(stringBuilder3.append(ZKMStringUtils.repeatChar(bh, integer3)).append("API call warnings disabled.").toString());
            }
        }

        printWriter.println(message4);
    }

    public void printInputLocations(InputFileLocation[] inputFileLocations, PrintWriter printWriter) {
        for (InputFileLocation inputFileLocation : inputFileLocations) {
            printWriter.println(
                    "\t" + inputFileLocation.getName() + (inputFileLocation.isArchiveEntry() ? " opened from " + inputFileLocation.getArchivePath() : "")
            );
        }
    }

    public void warnUnmatchedClause(String text, String text2, MessageReporter messageReporter1) {
        if (text.toLowerCase().endsWith(".class")) {
            messageReporter1.reportWarning("WARNING:", text2 + " clause '" + text + "' not matched to any class");
        } else {
            messageReporter1.reportWarning("WARNING:", text2 + " clause '" + text + "' not matched to any file");
        }
    }

    public void warnUnmatchedSkipClauses(Set set1, Set set2, MessageReporter messageReporter1) {
        if (this.nestedSkipPaths.size() + this.skipPaths.size() > set1.size()) {
            int index = 0;
            int be = 0;

            for (List list3 = this.skipPaths; be < list3.size(); list3 = this.skipPaths) {
                String text = (String) this.skipPaths.get(index);
                if (!set1.contains(text)) {
                    this.warnUnmatchedClause(text, "Skip", messageReporter1);
                }

                be = ++index;
            }

            index = 0;
            be = 0;

            for (List list1 = this.nestedSkipPaths; be < list1.size(); list1 = this.nestedSkipPaths) {
                String text2 = (String) this.nestedSkipPaths.get(index);
                if (!set1.contains(text2)) {
                    this.warnUnmatchedClause(text2, "Skip", messageReporter1);
                }

                be = ++index;
            }
        }

        if (this.nestedUnskipPaths.size() + this.unskipPaths.size() > set2.size()) {
            int index2 = 0;
            int bd = index2;

            for (List list2 = this.unskipPaths; bd < list2.size(); list2 = this.unskipPaths) {
                String text3 = (String) this.unskipPaths.get(index2);
                if (!set2.contains(text3)) {
                    this.warnUnmatchedClause(text3, "Unskip", messageReporter1);
                }

                bd = ++index2;
            }

            for (int i = 0; i < this.nestedUnskipPaths.size(); i++) {
                String text4 = (String) this.nestedUnskipPaths.get(i);
                if (!set2.contains(text4)) {
                    this.warnUnmatchedClause(text4, "Unskip", messageReporter1);
                }
            }
        }
    }

    public void addUniquePath(String text, Set set1, ScriptEnvironment scriptEnvironment1) {
        if (text.length() == 0) {
            scriptEnvironment1.logFatalError(
                    "Empty file path \"" + text + "\" in \"" + this.getStatementName() + "\" statement at line " + this.getStatementLine() + "."
            );
        } else if (!set1.add(text)) {
            scriptEnvironment1.logWarning(
                    "\""
                            + text
                            + "\" appears more than once in \""
                            + this.getStatementName()
                            + "\" statement at line "
                            + this.getStatementLine()
                            + ". First occurrence will be used."
            );
        }
    }

    public String computeSha256(File file1, ScriptEnvironment scriptEnvironment1) {
        try {
            Sha256Digester sha256Digester = new Sha256Digester(file1.getAbsolutePath());
            return sha256Digester.getHexDigest().toLowerCase();
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            scriptEnvironment1.logFatalError("'" + file1.getAbsolutePath() + "' couldn't be analyzed : '" + noSuchAlgorithmException + "' (1)");
        } catch (IOException iOException) {
            scriptEnvironment1.logFatalError("'" + file1.getAbsolutePath() + "' couldn't be analyzed : '" + iOException + "' (2)");
        }

        return null;
    }

    @Override
    public void execute(Object context, Object scriptEnvironment) throws ZKMException, IOException {
        ScriptEnvironment scriptEnvironment1 = (ScriptEnvironment) scriptEnvironment;
        scriptEnvironment1.buildIgnoreMissingReferencesSpec();
        int count = this.jjtGetNumChildren();
        int messageCount = scriptEnvironment1.getMessageCount();
        int warningCount = scriptEnvironment1.getWarningCount();
        int errorCount = scriptEnvironment1.getErrorCount();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashSet linkedHashSet1 = new LinkedHashSet();
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        LinkedHashSet linkedHashSet3 = new LinkedHashSet();
        LinkedHashSet linkedHashSet4 = new LinkedHashSet();
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList1 = new ArrayList();
        ArrayList arrayList2 = new ArrayList();

        for (int i = 0; i < count; i++) {
            ZKMScriptNode zkmScriptNode = this.jjtGetChild(i);
            zkmScriptNode.execute(this, scriptEnvironment1);
            if (zkmScriptNode instanceof ScriptValueNode) {
                String text = ((ScriptValueNode) zkmScriptNode).getValue().trim();
                if (zkmScriptNode instanceof ZKMScriptASTStringLiteral) {
                    this.addUniquePath(text, linkedHashSet, scriptEnvironment1);
                    arrayList.add(ArchivePathFilter.ACCEPT_ALL);
                    arrayList1.add(null);
                    arrayList2.add(null);
                } else if (zkmScriptNode instanceof ASTSkipArchivePath) {
                    if (text.indexOf("!") == -1) {
                        this.addUniquePath(text, linkedHashSet1, scriptEnvironment1);
                    } else {
                        String text2 = text.replace('\\', '/');
                        text2 = ZKMStringUtils.replaceAll(text2, "!/", "!");
                        if (!text2.equals(text)) {
                            scriptEnvironment1.logMessage(
                                    "-\""
                                            + text
                                            + "\" changed to -\""
                                            + text2
                                            + "\" in \""
                                            + this.getStatementName()
                                            + "\" statement at line "
                                            + this.getStatementLine()
                                            + "."
                            );
                        }

                        this.addUniquePath(text2, linkedHashSet3, scriptEnvironment1);
                    }
                } else if (zkmScriptNode instanceof ASTUnSkipArchivePath) {
                    if (text.indexOf("!") == -1) {
                        this.addUniquePath(text, linkedHashSet2, scriptEnvironment1);
                    } else {
                        String text3 = text.replace('\\', '/');
                        text3 = ZKMStringUtils.replaceAll(text3, "!/", "!");
                        if (!text3.equals(text)) {
                            scriptEnvironment1.logMessage(
                                    "+\""
                                            + text
                                            + "\" changed to +\""
                                            + text3
                                            + "\" in \""
                                            + this.getStatementName()
                                            + "\" statement at line "
                                            + this.getStatementLine()
                                            + "."
                            );
                        }

                        this.addUniquePath(text3, linkedHashSet4, scriptEnvironment1);
                    }
                } else {
                    scriptEnvironment1.logFatalError(
                            "'"
                                    + this.getStatementName()
                                    + "' statement had "
                                    + zkmScriptNode.getClass().getName()
                                    + " as child "
                                    + i
                                    + " at line "
                                    + this.getStatementLine()
                                    + ". (1)"
                    );
                }
            } else if (zkmScriptNode instanceof ASTFileFilter) {
                arrayList.set(arrayList.size() - 1, (ArchivePathFilter) zkmScriptNode);
            } else if (zkmScriptNode instanceof ASTLoadParameter) {
                ASTLoadParameter loadParameter = (ASTLoadParameter) zkmScriptNode;
                if (loadParameter.getParameterName().equals("expectedInitial_SHA256")) {
                    String text4 = (String) arrayList1.get(arrayList1.size() - 1);
                    if (text4 != null) {
                        scriptEnvironment1.logWarning(
                                "Extra 'expectedInitial_SHA256' value '"
                                        + loadParameter.getValue(0)
                                        + "' in '"
                                        + this.getStatementName()
                                        + "' statement. First value '"
                                        + text4
                                        + "' will be used."
                        );
                    } else {
                        arrayList1.set(arrayList1.size() - 1, loadParameter.getValue(0));
                    }
                } else {
                    String text5 = (String) arrayList2.get(arrayList2.size() - 1);
                    if (text5 != null) {
                        scriptEnvironment1.logWarning(
                                "Extra 'expectedFinal_SHA256' value '"
                                        + loadParameter.getValue(0)
                                        + "' in '"
                                        + this.getStatementName()
                                        + "' statement. First value '"
                                        + text5
                                        + "' will be used."
                        );
                    } else {
                        arrayList2.set(arrayList2.size() - 1, loadParameter.getValue(0));
                    }
                }
            } else if (zkmScriptNode instanceof ASTOpenNestedArchivesParameter) {
                ASTOpenNestedArchivesParameter openNestedArchivesParameter = (ASTOpenNestedArchivesParameter) zkmScriptNode;
                if (openNestedArchivesParameter.getValue(0).equals("false")) {
                    this.openNestedArchives = false;
                }
            } else {
                scriptEnvironment1.logFatalError(
                        "'"
                                + this.getStatementName()
                                + "' statement had "
                                + zkmScriptNode.getClass().getName()
                                + " as child "
                                + i
                                + " at line "
                                + this.getStatementLine()
                                + ". (2)"
                );
            }
        }

        this.openPathEntries = new ArrayList(linkedHashSet.size());
        int bf = 0;

        for (Iterator iterator = linkedHashSet.iterator(); iterator.hasNext(); bf++) {
            String text6 = (String) iterator.next();
            this.openPathEntries.add(new OpenPathEntry(text6, (ArchivePathFilter) arrayList.get(bf), (String) arrayList1.get(bf), (String) arrayList2.get(bf)));
        }

        this.skipPaths = new ArrayList(linkedHashSet1);
        this.unskipPaths = new ArrayList(linkedHashSet2);
        this.nestedSkipPaths = new ArrayList(linkedHashSet3);
        this.nestedUnskipPaths = new ArrayList(linkedHashSet4);
        Integer integer1 = errorCount;
        Integer integer = warningCount;
        this.executeStatement(scriptEnvironment1, messageCount, integer, integer1);
    }

    public void processInputPath(String text, File file1, OpenPathEntry openPathEntry, Set set1, List list1, List list2,
            List list3, List list4, Map map1, Set set2, Set set3, Set set4, Set set5, Set set6, Set set7, Set set8,
            Set set9, ScriptEnvironment scriptEnvironment1, ZipOutputTarget zipOutputTarget, Set set10,
            MessageReporter messageReporter1) throws ZKMException, IOException {
        if (!file1.exists()) {
            scriptEnvironment1.logFatalError("'" + file1.getAbsolutePath() + "' does not exist. (3)");
        } else if (file1.isFile() && !file1.isDirectory()) {
            String expectedInitialSha256 = openPathEntry.getExpectedInitialSha256();
            if (expectedInitialSha256 != null) {
                this.verifySha256(file1, expectedInitialSha256, scriptEnvironment1);
            }

            String expectedFinalSha256 = openPathEntry.getExpectedFinalSha256();
            if (text.endsWith(".class")) {
                set1.add(new InputFileLocation(openPathEntry.getExpectedFinalSha256(), file1));
                scriptEnvironment1.setLooseClassFilesLoaded(true);
            } else {
                if (HiddenOptionFlags.DETERMINISTIC_OUTPUT && !HiddenOptionFlags.USE_PARALLEL && scriptEnvironment1.isVerbose()) {
                    String text2 = this.computeSha256(file1, scriptEnvironment1);
                    PrintWriter printWriter = scriptEnvironment1.getLogWriter();
                    printWriter.println("\tFile '" + file1.getAbsolutePath() + "' has SHA256 hash '" + text2 + "'");
                }

                boolean archiveFile = false;

                try {
                    archiveFile = ZKMFileUtils.isArchiveFile(file1);
                } catch (IOException iOException1) {
                    scriptEnvironment1.logFatalError("FILE ERROR '" + file1.getAbsolutePath() + "' : " + iOException1);
                }

                if (archiveFile) {
                    File file3 = null;

                    try {
                        file3 = ZKMFileUtils.copyFileToTemp(file1);
                    } catch (IOException iOException) {
                        scriptEnvironment1.logFatalError("Could not create temporary file in '" + TempFileManager.tempDirPath + "' : " + iOException + " (1)");
                    }

                    ZKMAssert.assertNotNull(file3, "Null temporary file : '" + TempFileManager.tempDirPath + "'");
                    boolean openNestedArchives = this.openNestedArchives;
                    List list5 = this.nestedSkipPaths;
                    List list6 = this.nestedUnskipPaths;
                    String absolutePath = file1.getAbsolutePath();
                    MessageReporter messageReporter2 = messageReporter1;
                    Set set11 = set10;
                    ZipOutputTarget zipOutputTarget1 = zipOutputTarget;
                    ArchiveScanner.scanArchive(
                            file3,
                            set1,
                            map1,
                            openPathEntry,
                            openNestedArchives,
                            list5,
                            list6,
                            set2,
                            set3,
                            set4,
                            set5,
                            set6,
                            set7,
                            set8,
                            set9,
                            absolutePath,
                            (SourceArchive) null,
                            zipOutputTarget1,
                            set11,
                            messageReporter2
                    );
                } else if (text.endsWith(".jad")) {
                    list1.add(new InputFileLocation(expectedFinalSha256, file1));
                } else if (ZKMFileUtils.isXmlFileName(text)) {
                    list2.add(new InputFileLocation(expectedFinalSha256, file1));
                } else if (ZKMFileUtils.isYamlFileName(text)) {
                    list3.add(new InputFileLocation(expectedFinalSha256, file1));
                } else if (ZKMFileUtils.isPropertiesFileName(text)) {
                    list4.add(new InputFileLocation(expectedFinalSha256, file1));
                } else {
                    scriptEnvironment1.logFatalError("File '" + file1.getAbsolutePath() + "' not a recognized type.");
                }
            }
        } else if (!file1.isFile() && file1.isDirectory()) {
            ArchivePathFilter archivePathFilter = openPathEntry.getFilter();
            String[] strings = file1.list(new ClassFileNameFilter());
            if (strings != null) {
                for (int i = 0; i < strings.length; i++) {
                    File file2 = new File(file1, strings[i]);
                    if (archivePathFilter.acceptsPath(file2.getAbsolutePath())) {
                        set1.add(new InputFileLocation(file2));
                        scriptEnvironment1.setLooseClassFilesLoaded(true);
                    } else {
                        messageReporter1.reportInfo(
                                "INFO:",
                                "Filtering out path '"
                                        + file2.getAbsolutePath()
                                        + "' because it does not match specified filter '"
                                        + archivePathFilter.toFilterExpression()
                                        + "' (B)"
                        );
                    }
                }
            }
        } else {
            scriptEnvironment1.logFatalError("'" + file1.getPath() + "' couldn't be recognized : " + file1.isDirectory() + " : " + file1.isFile());
        }
    }
}
