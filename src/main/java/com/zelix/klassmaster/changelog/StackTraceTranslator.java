package com.zelix.klassmaster.changelog;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.changelog.parser.*;
import com.zelix.klassmaster.classfile.ClassFileBase;
import com.zelix.klassmaster.classfile.MethodInfo;
import com.zelix.klassmaster.classfile.MethodSignature;
import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.constpool.ResolvedMethodRef;
import com.zelix.klassmaster.classfile.hierarchy.ClasspathClassResolver;
import com.zelix.klassmaster.classfile.hierarchy.ZKMClasspath;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ClassLookupException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMRuntimeException;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.util.*;
import java.util.Map.Entry;

public class StackTraceTranslator {
    public static long ownerThreadId;
    private static String[] opaqueStrings;

    static {
        d(new String[5]);
        ownerThreadId = -1L;
    }

    private final int maxCallPaths = 16000;
    private final int maxCandidateSets = 2000;
    public LoadedChangeLog changeLog;
    public ClasspathClassResolver classResolver;
    public boolean initialized;
    public String mergeMessages;
    public List changeLogFileNames;
    public ZKMClasspath classpath;

    public StackTraceTranslator(List list1, ZKMClasspath zkmClasspath) {
        if (list1 != null && list1.size() != 0) {
            this.changeLogFileNames = list1;
            this.classpath = zkmClasspath;
            acquireThreadOwnership();
        } else {
            throw new IllegalArgumentException("Input change log file name must be provided");
        }
    }

    public static synchronized void releaseThreadOwnership() {
        long currentThreadId = ZKMUtils.getCurrentThreadId();
        if (ownerThreadId != -1L && currentThreadId == ownerThreadId) {
            ownerThreadId = -1L;
        }
    }

    public static synchronized void acquireThreadOwnership() {
        long currentThreadId = ZKMUtils.getCurrentThreadId();
        if (ownerThreadId != -1L && currentThreadId != ownerThreadId) {
            throw new ZKMRuntimeException(
                    "FATAL ERROR: : Zelix KlassMaster Stack Trace Translate Tool is not thread safe. If you need to run more than once instance concurrently then each instance must run in a separate JVM."
            );
        }

        ownerThreadId = currentThreadId;
    }

    public static void d(String[] strings) {
        opaqueStrings = strings;
    }

    public static String[] getOpaqueStrings() {
        return opaqueStrings;
    }

    public List translateToTraces(String text, boolean flag) throws ZKMException, IOException {
        if (text == null) {
            throw new IllegalArgumentException("Stack trace is null");
        }

        if (!this.initialized) {
            this.initialize();
        }

        ParsedStackTrace parsedStackTrace = new ParsedStackTrace(text);
        List list1;
        if (this.classResolver != null && flag) {
            try {
                ArrayList arrayList = new ArrayList(parsedStackTrace.getLineCount());
                Enumeration enumeration = parsedStackTrace.enumerateReversed();

                while (enumeration.hasMoreElements()) {
                    StackTraceFrameLine stackTraceFrameLine = (StackTraceFrameLine) enumeration.nextElement();
                    arrayList.add(this.resolveFrameLine(stackTraceFrameLine, this.classResolver, this.changeLog));
                }

                List list2 = this.buildCandidateSets(arrayList, this.classResolver);
                list1 = this.createTranslations(list2);
            } catch (TraceClassNotFoundException traceClassNotFoundException) {
                throw new StackTraceTranslateException(
                        "Class '" + traceClassNotFoundException.getClassName() + "' not found in obfuscated bytecode classpath '" + this.classpath.getClasspath() + "'"
                );
            } catch (ClassLookupException classLookupException) {
                throw new StackTraceTranslateException(classLookupException.getMessage() + " : '" + this.classpath.getClasspath() + "'");
            }
        } else {
            list1 = new ArrayList(0);
            ParsedLineStackTrace parsedLineStackTrace = new ParsedLineStackTrace(parsedStackTrace, this.changeLog);
            list1.add(parsedLineStackTrace);
        }

        return list1;
    }

    public boolean canCall(MethodInfo methodInfo1, MethodInfo methodInfo2, HashMap hashMap,
            ClasspathClassResolver classpathClassResolver) throws ZKMException, IOException {
        TwoKeyMap twoKeyMap = this.getInvokedMethods(methodInfo1, hashMap, classpathClassResolver).getTwoKeyMap(methodInfo2.getNameAndDescriptor());
        if (twoKeyMap == null) {
            return false;
        }

        Enumeration enumeration = twoKeyMap.keys();

        while (enumeration.hasMoreElements()) {
            ProgramClass programClass1 = (ProgramClass) enumeration.nextElement();
            ProgramClass programClass2 = methodInfo2.getOwnerProgramClass();
            Iterator iterator = twoKeyMap.getInnerMap(programClass1).keySet().iterator();

            while (iterator.hasNext()) {
                switch ((Integer) iterator.next()) {
                    case 182:
                        if (programClass1 != programClass2
                                && !classpathClassResolver.isSubclassOf(programClass1.getClassName(), programClass2.getClassName())
                                && !classpathClassResolver.isSubclassOf(programClass2.getClassName(), programClass1.getClassName())) {
                            break;
                        }

                        return true;
                    case 183:
                        if (programClass1 != programClass2 && !classpathClassResolver.isSubclassOf(programClass1.getClassName(), programClass2.getClassName())) {
                            break;
                        }

                        return true;
                    case 184:
                        if (programClass1 == programClass2) {
                            return true;
                        }
                        break;
                    case 185:
                        if (classpathClassResolver.implementsInterface(programClass2.getClassName(), programClass1.getClassName())) {
                            return true;
                        }
                }
            }
        }

        return false;
    }

    public String translate(String text, boolean flag) throws ZKMException, IOException {
        return this.translate(text, flag, 2);
    }

    public LoadedChangeLog loadChangeLog(String text) throws ZKMException, IOException {
        BufferedReader bufferedReader = null;
        ChangeLogSimpleNode changeLogSimpleNode = null;
        boolean flag = false;

        LoadedChangeLog loadedChangeLog;
        try {
            flag = true;
            loadedChangeLog = new LoadedChangeLog(text);
            String text2 = ChangeLogMapping.readChangeLogEncoding(new File(text));
            ChangeLogParser changeLogParser;
            if (text2 != null) {
                bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(text), text2));
                changeLogParser = ChangeLogParser.instance;
            } else {
                bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(text)));
                changeLogParser = ChangeLogParser.instance;
            }

            if (changeLogParser == null) {
                new ChangeLogParser(bufferedReader);
            } else {
                ChangeLogParser.ReInit(bufferedReader);
            }

            changeLogSimpleNode = ChangeLogParser.Input();
            LoadedChangeLog loadedChangeLog1 = loadedChangeLog;
            changeLogSimpleNode.interpret((ChangeLogNode) null, 30872, 34067, 41973, loadedChangeLog1);
            if (changeLogSimpleNode.jjtGetNumChildren() == 0) {
                loadedChangeLog = null;
                flag = false;
            } else {
                loadedChangeLog.mapMethodParameterTypes();
                flag = false;
            }
        } catch (UnsupportedEncodingException unsupportedEncodingException) {
            throw new StackTraceTranslateException("File Error : UnsupportedEncodingException in \"" + text + "\"");
        } catch (FileNotFoundException fileNotFoundException) {
            throw new StackTraceTranslateException("File Error : Couldn't open file \"" + text + "\"");
        } catch (ChangeLogTokenMgrError changeLogTokenMgrError) {
            throw new StackTraceTranslateException("Lexical error while reading \"" + text + "\" : \"" + changeLogTokenMgrError.getMessage() + "\"");
        } catch (ChangeLogParseException changeLogParseException) {
            throw new StackTraceTranslateException("Parse error while reading \"" + text + "\" : \"" + changeLogParseException.getMessage() + "\"");
        } finally {
            if (flag) {
                if (changeLogSimpleNode != null) {
                    changeLogSimpleNode.dump();
                }

                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (IOException iOException) {}
                }
            }
        }

        if (changeLogSimpleNode != null) {
            changeLogSimpleNode.dump();
        }

        try {
            bufferedReader.close();
        } catch (IOException iOException1) {}

        return loadedChangeLog;
    }

    public void initialize() throws ZKMException, IOException {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        Iterator iterator = this.changeLogFileNames.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            LoadedChangeLog loadedChangeLog = this.loadChangeLog(text);
            if (loadedChangeLog == null) {
                throw new StackTraceTranslateException("Change log '" + text + "' appears to contain no change log data.");
            }

            if (this.changeLog == null) {
                this.changeLog = loadedChangeLog;
            } else {
                try {
                    this.changeLog.mergeWith(loadedChangeLog, printWriter);
                } catch (ChangeLogMergeException changeLogMergeException) {
                    throw new StackTraceTranslateException(changeLogMergeException.getMessage());
                }
            }
        }

        this.mergeMessages = stringWriter.toString();
        if (this.classpath != null) {
            this.classResolver = new ClasspathClassResolver(this.classpath, ZKMFileUtils.caseSensitiveFileSystem);
        }

        this.initialized = true;
    }

    public List buildCandidateSets(List list1,
            ClasspathClassResolver classpathClassResolver) throws ZKMException, IOException {
        HashMap hashMap = ZKMUtils.createHashMap();
        ArrayList arrayList = new ArrayList();
        boolean validFrame = false;
        ResolvedStackTraceLine resolvedStackTraceLine = null;

        for (int i = 0; i < list1.size(); i++) {
            ResolvedStackTraceLine resolvedStackTraceLine1 = (ResolvedStackTraceLine) list1.get(i);
            List list2 = resolvedStackTraceLine1.getMethodCandidates();
            if (i == 0) {
                this.startCallPaths(arrayList, resolvedStackTraceLine1);
            } else if (!resolvedStackTraceLine1.isValidFrame()) {
                ListIterator listIterator1 = arrayList.listIterator();

                while (listIterator1.hasNext()) {
                    StackTraceCallPath stackTraceCallPath2 = (StackTraceCallPath) listIterator1.next();
                    stackTraceCallPath2.addUnresolvedFrame(resolvedStackTraceLine1);
                }
            } else if (!resolvedStackTraceLine.isValidFrame()) {
                this.extendCallPaths(resolvedStackTraceLine1, arrayList, list2, validFrame);
            } else {
                ArrayList arrayList1 = new ArrayList(arrayList.size());
                ListIterator listIterator = arrayList.listIterator();

                while (listIterator.hasNext()) {
                    StackTraceCallPath stackTraceCallPath = (StackTraceCallPath) listIterator.next();
                    listIterator.remove();
                    arrayList1.add(stackTraceCallPath);
                    MethodInfo methodInfo1 = stackTraceCallPath.getLastMethod();

                    for (int j = 0; j < list2.size(); j++) {
                        MethodInfo methodInfo2 = ((TraceMethodCandidate) list2.get(j)).method;
                        if (this.canCall(methodInfo1, methodInfo2, hashMap, classpathClassResolver)) {
                            StackTraceCallPath stackTraceCallPath1 = (StackTraceCallPath) stackTraceCallPath.clone();
                            stackTraceCallPath1.addMethodFrame(resolvedStackTraceLine1, methodInfo2);
                            listIterator.add(stackTraceCallPath1);
                        }
                    }
                }

                if (arrayList.size() == 0) {
                    arrayList = arrayList1;
                    this.extendCallPaths(resolvedStackTraceLine1, arrayList, list2, validFrame);
                }
            }

            resolvedStackTraceLine = resolvedStackTraceLine1;
            if (!validFrame) {
                validFrame = resolvedStackTraceLine1.isValidFrame();
            }

            if (arrayList.size() > 16000) {
                throw new StackTraceTranslateException(
                        "Bytecode analysis exceeded maximum complexity threshold (A). "
                                + arrayList.size()
                                + " > "
                                + 16000
                                + ". Try translating just the final lines of the stack trace."
                );
            }
        }

        ArrayList arrayList2 = new ArrayList(arrayList.size());

        for (int i = 0; i < arrayList.size(); i++) {
            arrayList2.add(new FrameCandidateSets((StackTraceCallPath) arrayList.get(i)));
        }

        if (arrayList.size() > 2000) {
            throw new StackTraceTranslateException(
                    "Bytecode analysis exceeded maximum complexity threshold (B). "
                            + arrayList.size()
                            + " > "
                            + 2000
                            + ". Try translating just the final lines of the stack trace."
            );
        }

        int bd;
        do {
            bd = arrayList2.size();

            for (int i = 0; i < arrayList2.size() - 1; i++) {
                FrameCandidateSets frameCandidateSets = (FrameCandidateSets) arrayList2.get(i);
                ListIterator listIterator2 = arrayList2.listIterator(i + 1);

                while (listIterator2.hasNext()) {
                    FrameCandidateSets frameCandidateSets1 = (FrameCandidateSets) listIterator2.next();
                    if (frameCandidateSets.isMergeableWith(frameCandidateSets1)) {
                        frameCandidateSets.mergeWith(frameCandidateSets1);
                        listIterator2.remove();
                    }
                }
            }
        } while (arrayList2.size() < bd);

        return arrayList2;
    }

    public void startCallPaths(List list1, ResolvedStackTraceLine resolvedStackTraceLine) {
        List list2 = resolvedStackTraceLine.getMethodCandidates();
        if (resolvedStackTraceLine.isValidFrame() && list2.size() > 0) {
            for (int i = 0; i < list2.size(); i++) {
                TraceMethodCandidate traceMethodCandidate = (TraceMethodCandidate) list2.get(i);
                MethodInfo methodInfo1 = traceMethodCandidate.method;
                if (methodInfo1 == null) {
                    methodInfo1 = resolvedStackTraceLine.getProgramClass().findMethodBySignature(new MethodSignature(traceMethodCandidate.methodNameAndDescriptor));
                }

                StackTraceCallPath stackTraceCallPath1 = new StackTraceCallPath();
                stackTraceCallPath1.addMethodFrame(resolvedStackTraceLine, methodInfo1);
                list1.add(stackTraceCallPath1);
            }
        } else {
            StackTraceCallPath stackTraceCallPath = new StackTraceCallPath();
            stackTraceCallPath.addUnresolvedFrame(resolvedStackTraceLine);
            list1.add(stackTraceCallPath);
        }
    }

    public ResolvedStackTraceLine resolveFrameLine(StackTraceFrameLine stackTraceFrameLine,
            ClasspathClassResolver classpathClassResolver,
            LoadedChangeLog loadedChangeLog) throws ZKMException, IOException {
        boolean flag = false;
        if (stackTraceFrameLine.isValidFrame()) {
            flag = !loadedChangeLog.hasClassMapping(stackTraceFrameLine.getClassName());
        }

        return new ResolvedStackTraceLine(stackTraceFrameLine, classpathClassResolver, flag);
    }

    public ThreeKeyConcurrentMap getInvokedMethods(MethodInfo methodInfo1, HashMap hashMap,
            ClasspathClassResolver classpathClassResolver) throws ZKMException, IOException {
        ThreeKeyConcurrentMap threeKeyConcurrentMap = (ThreeKeyConcurrentMap) hashMap.get(methodInfo1);
        if (threeKeyConcurrentMap == null) {
            threeKeyConcurrentMap = new ThreeKeyConcurrentMap(27, 5, 5);
            HashMap hashMap1 = ZKMUtils.createHashMap(27);
            methodInfo1.collectMethodInvokeOpcodes(hashMap1);
            Iterator iterator = hashMap1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                ResolvedMethodRef resolvedMethodRef = (ResolvedMethodRef) entry.getKey();
                if (!ClassFileBase.isSignaturePolymorphicOwner(resolvedMethodRef.getReferencedClassName())) {
                    Integer integer = (Integer) entry.getValue();
                    String referencedClassName = resolvedMethodRef.getReferencedClassName();
                    ProgramClass programClass1 = classpathClassResolver.loadProgramClass(referencedClassName);
                    threeKeyConcurrentMap.putValue(resolvedMethodRef.getSignatureString(), programClass1, integer, integer);
                }
            }

            hashMap.put(methodInfo1, threeKeyConcurrentMap);
        }

        return threeKeyConcurrentMap;
    }

    public String translate(String text, boolean flag, int value) throws ZKMException, IOException {
        StringBuilder stringBuilder = new StringBuilder();
        BooleanFlag booleanFlag = new BooleanFlag();
        String[] strings = this.translateAlternatives(text, flag, value, booleanFlag);
        if (!booleanFlag.getValue()) {
            stringBuilder.append(
                    "NOTE: None of the classes in the stack trace were found in the change log or no stack trace lines found. Is the correct change log selected?  Do the stack trace lines start with 'at'?"
            );
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }

        if (strings.length == 1) {
            label37:
            {
                StringBuilder stringBuilder2;
                String text2;
                if (flag) {
                    if (this.classpath != null) {
                        break label37;
                    }

                    stringBuilder2 = stringBuilder;
                    text2 = "NOTE: Obfuscated bytecode not analyzed so there could be multiple possible methods for each trace line.";
                } else {
                    stringBuilder2 = stringBuilder;
                    text2 = "NOTE: Obfuscated bytecode not analyzed so there could be multiple possible methods for each trace line.";
                }

                stringBuilder2.append(text2);
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }

            stringBuilder.append(strings[0]);
        } else {
            stringBuilder.append("NOTE: " + strings.length + " translated stack traces are possible.");
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);

            for (int i = 0; i < strings.length; i++) {
                String text3 = "Possible stack trace " + (i + 1) + " of " + strings.length + "...";
                stringBuilder.append(text3 + HiddenOptionFlags.LINE_SEPARATOR);
                StringBuilder stringBuilder1 = new StringBuilder();
                int bc = text3.length();
                Integer integer = 61;
                stringBuilder.append(stringBuilder1.append(ZKMStringUtils.repeatChar(bc, integer)).append(HiddenOptionFlags.LINE_SEPARATOR).toString());
                stringBuilder.append(strings[i]);
                if (i < strings.length - 1) {
                    stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                }
            }
        }

        if (this.mergeMessages != null && this.mergeMessages.length() > 0) {
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(this.mergeMessages);
        }

        return stringBuilder.toString();
    }

    public String[] translateAlternatives(String text, boolean flag, int value,
            BooleanFlag booleanFlag) throws ZKMException, IOException {
        booleanFlag.setValue(false);
        List list1 = this.translateToTraces(text, flag);
        String[] strings = new String[list1.size()];

        for (int i = 0; i < strings.length; i++) {
            TranslatedStackTrace translatedStackTrace = (TranslatedStackTrace) list1.get(i);
            if (translatedStackTrace.hasMappedClasses()) {
                booleanFlag.setValue(true);
            }

            strings[i] = translatedStackTrace.format(value, this.changeLog, flag ? this.classResolver : null);
        }

        Arrays.sort(strings);
        return strings;
    }

    public String translateClassName(String text) throws ZKMException, IOException {
        if (!this.initialized) {
            this.initialize();
        }

        boolean flag = text.indexOf("/") > -1;
        String text2;
        LoadedChangeLog loadedChangeLog;
        if (flag) {
            text2 = text.replace('/', '.');
            loadedChangeLog = this.changeLog;
        } else {
            text2 = text;
            loadedChangeLog = this.changeLog;
        }

        String newClassName = loadedChangeLog.getNewClassName(text2);
        if (newClassName == null) {
            return text;
        }

        if (flag) {
            newClassName = newClassName.replace('.', '/');
        }

        return newClassName;
    }

    public String getOriginalMethodName(String text, String text2, String[] strings,
            String text3) throws ZKMException, IOException {
        if (!this.initialized) {
            this.initialize();
        }

        return this.changeLog.getOriginalMethodName(text, text2, strings, text3);
    }

    public List createTranslations(List list1) throws StackTraceTranslateException {
        ArrayList arrayList = new ArrayList(list1.size());

        for (int i = 0; i < list1.size(); i++) {
            FrameCandidateSets frameCandidateSets = (FrameCandidateSets) list1.get(i);
            arrayList.add(new BytecodeTraceTranslation(frameCandidateSets, this.changeLog));
        }

        return arrayList;
    }

    public void extendCallPaths(ResolvedStackTraceLine resolvedStackTraceLine, List list1, List list2, boolean flag) {
        ListIterator listIterator = list1.listIterator();

        while (listIterator.hasNext()) {
            StackTraceCallPath stackTraceCallPath = (StackTraceCallPath) listIterator.next();
            listIterator.remove();

            for (int i = 0; i < list2.size(); i++) {
                MethodInfo methodInfo1 = ((TraceMethodCandidate) list2.get(i)).method;
                StackTraceCallPath stackTraceCallPath1 = (StackTraceCallPath) stackTraceCallPath.clone();
                stackTraceCallPath1.addMethodFrame(resolvedStackTraceLine, methodInfo1, flag);
                listIterator.add(stackTraceCallPath1);
            }
        }
    }

    public String[] getOriginalMethodSignatures(String text, String text2) throws ZKMException, IOException {
        String text3 = text;
        String text4;
        char character;
        if (!this.initialized) {
            this.initialize();
            text4 = text3;
            character = '/';
        } else {
            text4 = text3;
            character = '/';
        }

        text3 = text4.replace(character, '.');
        List list1 = this.changeLog.findOriginalMethods(text3, text2);
        String[] strings;
        if (list1 != null && list1.size() != 0) {
            strings = new String[list1.size()];

            for (int i = 0; i < list1.size(); i++) {
                ObjectPair objectPair = (ObjectPair) list1.get(i);
                String text5 = (String) objectPair.getSecond();
                strings[i] = (String) objectPair.getFirst() + "(" + (text5 != null ? text5 : "") + ")";
            }
        } else {
            strings = new String[]{text2};
        }

        return strings;
    }

    public void dispose() {
        if (this.classResolver != null) {
            this.classResolver.clearCaches();
        }

        releaseThreadOwnership();
    }
}
