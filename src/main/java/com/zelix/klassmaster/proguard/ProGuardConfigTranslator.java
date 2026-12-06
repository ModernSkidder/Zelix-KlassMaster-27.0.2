package com.zelix.klassmaster.proguard;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.classfile.attribute.Attribute;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.AbstractMessageLog;
import com.zelix.klassmaster.script.ExclusionStatementNames;
import com.zelix.klassmaster.util.ObservableHolder;
import com.zelix.klassmaster.util.SyncIndexedSet;
import com.zelix.klassmaster.util.ZKMStringUtils;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.Map.Entry;

public class ProGuardConfigTranslator extends AbstractMessageLog {
    public static final int LINE_NUMBER_TABLE_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("LineNumberTable");
    public static final int SOURCE_FILE_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("SourceFile");
    public static final int LOCAL_VARIABLE_TABLE_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("LocalVariableTable");
    public static final int ANNOTATION_ATTRIBUTES_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeInvisibleAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeInvisibleParameterAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeInvisibleTypeAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeInvisibleTypeAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeVisibleAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeVisibleParameterAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("RuntimeVisibleTypeAnnotations")
            | (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("AnnotationDefault");
    public static final int SIGNATURE_MASK;
    public static final int BRIDGE_MASK;
    public static final int LOCAL_VARIABLE_TYPE_TABLE_MASK;
    public static final int GENERICS_ATTRIBUTES_MASK;
    public static final int DEPRECATED_MASK;
    public static final int EXCEPTIONS_MASK;
    public static final int INNER_CLASSES_MASK;
    public static final int ENCLOSING_METHOD_MASK;
    public static final int METHOD_PARAMETERS_MASK;
    public static final int INNER_CLASS_INFO_MASK;

    static {
        Attribute.ATTRIBUTE_NAME_FLAGS.get("StackMap");
        Attribute.ATTRIBUTE_NAME_FLAGS.get("StackMapTable");
        SIGNATURE_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("Signature");
        BRIDGE_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("Bridge");
        LOCAL_VARIABLE_TYPE_TABLE_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("LocalVariableTypeTable");
        GENERICS_ATTRIBUTES_MASK = SIGNATURE_MASK | BRIDGE_MASK | LOCAL_VARIABLE_TYPE_TABLE_MASK;
        DEPRECATED_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("Deprecated");
        EXCEPTIONS_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("Exceptions");
        INNER_CLASSES_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("InnerClasses");
        ENCLOSING_METHOD_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("EnclosingMethod");
        METHOD_PARAMETERS_MASK = (Integer) Attribute.ATTRIBUTE_NAME_FLAGS.get("MethodParameters");
        INNER_CLASS_INFO_MASK = INNER_CLASSES_MASK | ENCLOSING_METHOD_MASK;
    }

    public String ignoreMissingReferencesStatement;
    public String removeMethodCallsIncludeStatement;
    public String fixedClassesStatement;
    public String printMappingFile;
    public String classObfuscationDictionary;
    public String baseDirectory;
    public boolean dontOptimize;
    public boolean overloadAggressively;
    public String unexcludeStatement;
    public String printUsageFile;
    public String accessedByReflectionExcludeStatement;
    public String trimStatement;
    public String packageObfuscationDictionary;
    public String obfuscateFlowExcludeStatement;
    public String methodParamChangesIncludeStatement;
    public String obfuscateStatement;
    public String trimExcludeStatement;
    public String printSeedsFile;
    public boolean dontObfuscate;
    public String obfuscateReferencesIncludeStatement;
    public String classpathStatement;
    public boolean dontUseMixedCaseClassNames;
    public String accessedByReflectionStatement;
    public boolean dontPreverify;
    public String applyMappingFile;
    public String targetPackageName;
    public String obfuscationDictionary;
    public String stringEncryptionUnexcludeStatement;
    public boolean dontShrink;
    public String obfuscateReferencesExcludeStatement;
    public String excludeStatement;
    public String obfuscateFlowUnexcludeStatement;
    public boolean keepParameterNames;
    public String templateScriptPath;
    public String methodParamChangesExcludeStatement;
    public String trimUnexcludeStatement;
    public String stringEncryptionExcludeStatement;
    public String removeMethodCallsExcludeStatement;
    public SyncIndexedSet classpathEntries = new SyncIndexedSet();
    public SyncIndexedSet ignoreMissingReferences = new SyncIndexedSet();
    public LinkedHashMap openArchives = new LinkedHashMap();
    public SyncIndexedSet removeMethodCallsIncludes = new SyncIndexedSet();
    public SyncIndexedSet removeMethodCallsExcludes = new SyncIndexedSet();
    public SyncIndexedSet trimExcludes = new SyncIndexedSet();
    public SyncIndexedSet trimUnexcludes = new SyncIndexedSet();
    public SyncIndexedSet trimParameters = new SyncIndexedSet();
    public SyncIndexedSet excludes = new SyncIndexedSet();
    public SyncIndexedSet unexcludes = new SyncIndexedSet();
    public SyncIndexedSet obfuscateParameters = new SyncIndexedSet();
    public SyncIndexedSet outputArchives = new SyncIndexedSet();
    public Set keepAttributePatterns = ZKMUtils.createHashSet();
    public int keptAttributesMask = 0;

    public ProGuardConfigTranslator(PrintWriter printWriter) {
        super(true);
        super.logWriter = printWriter;
    }

    public static void appendAndSeparatedStatement(String text, int value, SyncIndexedSet syncIndexedSet,
            StringBuilder stringBuilder, boolean flag) {
        int value2 = value;
        value2 = Math.max(value2, text.length() + 2);
        StringBuilder stringBuilder1;
        String text2;
        byte bf;
        if (syncIndexedSet.size() <= 0) {
            if (!flag) {
                return;
            }

            stringBuilder1 = stringBuilder;
            text2 = text;
            bf = 76;
        } else {
            stringBuilder1 = stringBuilder;
            text2 = text;
            bf = 76;
        }

        stringBuilder1.append(ZKMStringUtils.pad(text2, bf, value2 - 1, 32));
        int bc = 0;
        int bd = bc;

        for (int i = syncIndexedSet.size(); bd < i; i = syncIndexedSet.size()) {
            String text3 = (String) syncIndexedSet.getElementAt(bc);
            if (bc == 0) {
                stringBuilder.append(text3);
            } else {
                stringBuilder.append(ZKMStringUtils.pad(" ", 82, value2 - 1, 32));
                stringBuilder.append(text3);
            }

            if (bc < syncIndexedSet.size() - 1) {
                stringBuilder.append(' ');
                stringBuilder.append("and");
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }

            bd = ++bc;
        }

        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append(ZKMStringUtils.pad(";", 82, value2, 32));
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
    }

    public static void appendQuotedListStatement(String text, String text2, int value, SyncIndexedSet syncIndexedSet,
            StringBuilder stringBuilder) {
        int value2 = value;
        value2 = Math.max(value2, text.length() + 2);
        if (syncIndexedSet.size() > 0) {
            stringBuilder.append(ZKMStringUtils.pad(text, 76, value2 - 1, 32));
            if (text2 != null) {
                stringBuilder.append(text2);
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }

            int bc = 0;
            int bd = 0;

            for (int i = syncIndexedSet.size(); bd < i; i = syncIndexedSet.size()) {
                String text3;
                label29:
                {
                    text3 = (String) syncIndexedSet.getElementAt(bc);
                    StringBuilder stringBuilder1;
                    String text4;
                    byte bf;
                    if (bc == 0) {
                        if (text2 == null) {
                            stringBuilder.append("\"");
                            break label29;
                        }

                        stringBuilder1 = stringBuilder;
                        text4 = "\"";
                        bf = 82;
                    } else {
                        stringBuilder1 = stringBuilder;
                        text4 = "\"";
                        bf = 82;
                    }

                    stringBuilder1.append(ZKMStringUtils.pad(text4, bf, value2, 32));
                }

                stringBuilder.append(text3);
                stringBuilder.append("\"");
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                bd = ++bc;
            }

            stringBuilder.append(ZKMStringUtils.pad(";", 82, value2, 32));
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }
    }

    public static void appendAndSeparatedStatement(String text, int value, SyncIndexedSet syncIndexedSet,
            StringBuilder stringBuilder) {
        appendAndSeparatedStatement(text, value, syncIndexedSet, stringBuilder, false);
    }

    public static boolean createPreliminaryLogFile(final String[] array, final ObservableHolder observableHolder,
            final ObservableHolder observableHolder2) throws ZKMException, IOException {
        final File parent = new File(ZKMFileUtils.resolveDotRelativePath(ZKMFileUtils.normalizeSeparators((HiddenOptionFlags.DEFAULT_DIR != null) ? HiddenOptionFlags.DEFAULT_DIR : findDefaultDirectory(array)), null));
        if (!parent.exists()) {
            if (!parent.mkdirs()) {
                observableHolder2.setValue("ERROR: Could not create default directory '" + parent.getAbsolutePath() + "'.");
                return false;
            }
        } else if (!parent.isDirectory()) {
            observableHolder2.setValue("ERROR: Specified default directory '" + parent.getAbsolutePath() + "' is not a directory.");
            return false;
        }
        final File file = new File(parent, "ZKM_PG_log.txt");
        PrintWriter printWriter = null;
        try {
            printWriter = new PrintWriter(new FileWriter(file));
            printWriter.close();
        } catch (final IOException exception) {
            observableHolder2.setValue("ERROR: Couldn't create preliminary log file '" + parent.getAbsolutePath() + "' : '" + exception.getMessage() + "'");
            return false;
        } finally {
            if (printWriter != null) {
                printWriter.close();
            }
        }
        observableHolder.setValue(file);
        return true;
    }

    public static String findDefaultDirectory(String[] strings) {
        for (int i = 0; i < strings.length; i++) {
            String text = strings[i];
            if (text.equals("-basedirectory") && i < strings.length - 1 && strings[i + 1].length() > 0 && strings[i + 1].charAt(0) != '-') {
                return strings[i + 1];
            }
        }

        for (int i = 0; i < strings.length; i++) {
            String text2 = strings[i];
            if ((text2.equals("-printseeds") || text2.equals("-printmapping") || text2.equals("-printusage"))
                    && i < strings.length - 1
                    && strings[i + 1].length() > 0
                    && strings[i + 1].charAt(0) != '-') {
                String text3 = strings[i + 1];
                String parent = new File(text3).getParent();
                if (parent != null) {
                    return parent;
                }
            }
        }

        return ZKMFileUtils.USER_DIR;
    }

    public static void appendLineSeparatedStatement(String text, int value, SyncIndexedSet syncIndexedSet,
            StringBuilder stringBuilder) {
        int value2 = value;
        value2 = Math.max(value2, text.length() + 2);
        stringBuilder.append(ZKMStringUtils.pad(text, 76, value2 - 1, 32));
        int bc = 0;
        int bd = 0;

        for (int i = syncIndexedSet.size(); bd < i; i = syncIndexedSet.size()) {
            String text2 = (String) syncIndexedSet.getElementAt(bc);
            if (bc == 0) {
                stringBuilder.append(text2);
            } else {
                stringBuilder.append(ZKMStringUtils.pad(" ", 82, value2 - 1, 32));
                stringBuilder.append(text2);
            }

            if (bc < syncIndexedSet.size() - 1) {
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }

            bd = ++bc;
        }

        if (syncIndexedSet.size() > 0) {
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(ZKMStringUtils.pad(";", 82, value2, 32));
        } else {
            stringBuilder.append(";");
        }

        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
    }

    public static void appendQuotedListStatement(String text, int value, SyncIndexedSet syncIndexedSet,
            StringBuilder stringBuilder) {
        StringBuilder stringBuilder1 = stringBuilder;
        SyncIndexedSet syncIndexedSet1 = syncIndexedSet;
        Integer integer = value;
        appendQuotedListStatement(text, (String) null, integer, syncIndexedSet1, stringBuilder1);
    }

    public static String resolveZkmLogDir(String text) {
        if (HiddenOptionFlags.DEFAULT_DIR != null) {
            File file1 = new File(HiddenOptionFlags.DEFAULT_DIR);
            if (file1.exists() && file1.isDirectory()) {
                return file1.getAbsolutePath();
            }
        }

        if (text != null) {
            File file2 = new File(text);
            if (file2.exists() && file2.isDirectory()) {
                return file2.getAbsolutePath();
            }
        }

        File file3 = new File(ZKMFileUtils.USER_DIR);
        return file3.getAbsolutePath();
    }

    public static void appendMapStatement(int value, Map map1, StringBuilder stringBuilder) {
        int value2 = value;
        value2 = Math.max(value2, "open".length() + 2);
        if (map1.size() > 0) {
            stringBuilder.append(ZKMStringUtils.pad("open", 76, value2 - 1, 32));
            int bc = 0;

            for (Iterator iterator = map1.entrySet().iterator(); iterator.hasNext(); bc++) {
                Entry entry = (Entry) iterator.next();
                String text = (String) entry.getKey();
                if (bc == 0) {
                    stringBuilder.append("\"");
                } else {
                    stringBuilder.append(ZKMStringUtils.pad("\"", 82, value2, 32));
                }

                stringBuilder.append(text);
                stringBuilder.append("\"");
                String text2 = (String) entry.getValue();
                if (text2 != null && text2.length() > 0) {
                    stringBuilder.append(" ");
                    stringBuilder.append(text2);
                }

                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }

            stringBuilder.append(ZKMStringUtils.pad(";", 82, value2, 32));
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }
    }

    public void addRemoveMethodCallsInclude(Object context) {
        this.removeMethodCallsIncludes.add(context);
    }

    public String findScriptStatement(String text, String text2) {
        int index = text2.indexOf(text);

        while (index > -1 && !this.isWholeWordAt(index, text, text2)) {
            index = text2.indexOf(text, index + 1);
        }

        if (index > -1) {
            int index2 = text2.indexOf(";", index);
            if (index2 > -1) {
                return text2.substring(index, index2 + 1);
            }
        }

        return null;
    }

    public void mergeTemplateClasspath(StringBuilder stringBuilder) {
        boolean flag = this.classpathEntries.size() > 0;
        SyncIndexedSet syncIndexedSet = new SyncIndexedSet();
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append(
                "//"
                        + (flag ? (HiddenOptionFlags.PREPEND_PROGUARD_CLASSPATH ? "PREPENDING" : "Appending") : "Using")
                        + " '"
                        + "classpath"
                        + "' statement found in '"
                        + this.templateScriptPath
                        + "'"
        );
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        int index = this.classpathStatement.indexOf(34, 0);

        boolean flag2;
        while (true) {
            if (index > -1) {
                int index2 = this.classpathStatement.indexOf(34, index + 1);
                if (index2 > -1) {
                    syncIndexedSet.add(this.classpathStatement.substring(index + 1, index2));
                    index = this.classpathStatement.indexOf(34, index2 + 1);
                    continue;
                }

                this.logMessage("Error in using 'classpath' statement found in '" + this.templateScriptPath + "'. Unbalanced '\"' characters.");
                flag2 = HiddenOptionFlags.PREPEND_PROGUARD_CLASSPATH;
                break;
            }

            flag2 = HiddenOptionFlags.PREPEND_PROGUARD_CLASSPATH;
            break;
        }

        if (!flag2) {
            this.classpathEntries.addAll(syncIndexedSet);
        } else {
            syncIndexedSet.addAll(this.classpathEntries);
            this.classpathEntries = syncIndexedSet;
        }
    }

    public boolean isWholeWordAt(int index, String text, String text2) {
        int count = index + text.length();
        return text2.length() > count && !Character.isWhitespace(text2.charAt(count)) && text2.charAt(count) != ';'
                ? false
                : index <= 0 || Character.isWhitespace(text2.charAt(index - 1)) || text2.charAt(index - 1) == ';';
    }

    public void addIgnoreMissingReference(Object context) {
        this.ignoreMissingReferences.add(context);
    }

    public void setObfuscationDictionary(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.obfuscationDictionary != null && !this.obfuscationDictionary.equals(text2)) {
            this.logWarning("More than one value for ProGuard '-classobfuscationdictionary'. '" + text2 + "' replacing '" + this.obfuscationDictionary + "'.");
        }

        if (text2 != null && text2.length() > 0) {
            this.obfuscationDictionary = text2;
        }
    }

    public void setDontUseMixedCaseClassNames() {
        this.dontUseMixedCaseClassNames = true;
    }

    public void setPrintMapping(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.printMappingFile != null && !this.printMappingFile.equals(text2)) {
            this.logWarning("More than one value for ProGuard '-printmapping'. '" + text2 + "' replacing '" + this.printMappingFile + "'.");
        }

        this.printMappingFile = text2;
    }

    public void addKeepAttributePattern(Object context) {
        this.keepAttributePatterns.add(context);
    }

    public String getParentDirPath(File file1, String text) {
        return ZKMFileUtils.isRelativePath(text)
                ? new File(file1, text).getParentFile().getAbsolutePath()
                : new File(text).getParentFile().getAbsolutePath();
    }

    public String getProGuardLogDir() {
        File file1;
        if (this.baseDirectory != null) {
            file1 = new File(this.baseDirectory);
        } else {
            file1 = ZKMFileUtils.USER_DIR_FILE;
        }

        if (this.printSeedsFile != null) {
            return this.getParentDirPath(file1, this.printSeedsFile);
        } else if (this.printMappingFile != null && this.printMappingFile.trim().length() > 0) {
            return this.getParentDirPath(file1, this.printMappingFile);
        } else {
            return this.printUsageFile != null ? this.getParentDirPath(file1, this.printUsageFile) : file1.getAbsolutePath();
        }
    }

    public void addTrimUnexclude(String text) {
        String text2 = text;
        SyncIndexedSet syncIndexedSet;
        if (text2.indexOf(".^") > -1) {
            text2 = text2.replace(".^", ".");
            syncIndexedSet = this.trimUnexcludes;
        } else {
            syncIndexedSet = this.trimUnexcludes;
        }

        syncIndexedSet.add(text2);
    }

    public void setFlattenPackageHierarchy(String text) {
        this.targetPackageName = text;
    }

    public void setClassObfuscationDictionary(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.classObfuscationDictionary != null && !this.classObfuscationDictionary.equals(text2)) {
            this.logWarning(
                    "More than one value for ProGuard '-classobfuscationdictionary'. '" + text2 + "' replacing '" + this.classObfuscationDictionary + "'."
            );
        }

        if (text2 != null && text2.length() > 0) {
            this.classObfuscationDictionary = text2;
        }
    }

    public void addTrimExclude(String text) {
        String text2 = text;
        SyncIndexedSet syncIndexedSet;
        if (text2.indexOf(".^") > -1) {
            text2 = text2.replace(".^", ".");
            syncIndexedSet = this.trimExcludes;
        } else {
            syncIndexedSet = this.trimExcludes;
        }

        syncIndexedSet.add(text2);
    }

    public void appendTemplateStatement(String text, String text2, StringBuilder stringBuilder) {
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append("//Using '" + text + "' statement found in '" + this.templateScriptPath + "'");
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append(text2);
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
    }

    public void setPrintSeeds(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.printSeedsFile != null && !this.printSeedsFile.equals(text2)) {
            this.logWarning("More than one value for ProGuard '-printseeds'. '" + text2 + "' replacing '" + this.printSeedsFile + "'.");
        }

        if (text2 != null && text2.length() > 0) {
            this.printSeedsFile = text2;
        }

        this.setVerbose();
    }

    public void setDontShrink() {
        this.dontShrink = true;
    }

    public void setRepackageClasses(String text) {
        this.targetPackageName = text;
    }

    public String getSaveDirectory() {
        File file1;
        if (this.baseDirectory != null) {
            file1 = new File(this.baseDirectory);
        } else {
            file1 = ZKMFileUtils.USER_DIR_FILE;
        }

        String absolutePath;
        if (this.outputArchives != null) {
            if (this.outputArchives.size() > 0) {
                return this.getParentDirPath(file1, (String) this.outputArchives.getElementAt(0));
            }

            absolutePath = file1.getAbsolutePath();
        } else {
            absolutePath = file1.getAbsolutePath();
        }

        return absolutePath;
    }

    public void setVerbose() {
        this.verbose = true;
    }

    public void setDontPreverify() {
        this.dontPreverify = true;
    }

    public void setDontOptimize() {
        this.dontOptimize = true;
    }

    public void addClasspathEntries(Set set1) {
        this.classpathEntries.addAll(set1);
    }

    public void loadTemplateStatements(String text, String text2) {
        this.templateScriptPath = text2;
        StringBuilder stringBuilder = new StringBuilder();
        int index = 0;
        int index2 = 0;

        for (String[] strings = ExclusionStatementNames.EXCLUSION_STATEMENT_NAMES;
             index2 < strings.length;
             strings = ExclusionStatementNames.EXCLUSION_STATEMENT_NAMES
        ) {
            stringBuilder.append("'");
            stringBuilder.append(ExclusionStatementNames.EXCLUSION_STATEMENT_NAMES[index]);
            stringBuilder.append("'");
            if (index < ExclusionStatementNames.EXCLUSION_STATEMENT_NAMES.length - 2) {
                stringBuilder.append(", ");
            } else if (index < ExclusionStatementNames.EXCLUSION_STATEMENT_NAMES.length - 1) {
                stringBuilder.append(" or ");
            }

            index2 = ++index;
        }

        this.logMessage("Will examine contents of file '" + text2 + "' for possible " + stringBuilder.toString() + " statements.");

        for (String text3 : ExclusionStatementNames.EXCLUSION_STATEMENT_NAMES) {
            String text4 = this.findScriptStatement(text3, text);
            if (text4 != null) {
                this.logMessage("Using '" + text3 + "' statement found in '" + text2 + "'");
                if (text3.equals("classpath")) {
                    this.classpathStatement = text4;
                } else if (text3.equals("ignoreMissingReferences")) {
                    this.ignoreMissingReferencesStatement = text4;
                } else if (text3.equals("removeMethodCallsInclude")) {
                    this.removeMethodCallsIncludeStatement = text4;
                } else if (text3.equals("removeMethodCallsExclude")) {
                    this.removeMethodCallsExcludeStatement = text4;
                } else if (text3.equals("trimExclude")) {
                    this.trimExcludeStatement = text4;
                } else if (text3.equals("trimUnexclude")) {
                    this.trimUnexcludeStatement = text4;
                } else if (text3.equals("trim")) {
                    this.trimStatement = text4;
                } else if (text3.equals("obfuscateFlowExclude")) {
                    this.obfuscateFlowExcludeStatement = text4;
                } else if (text3.equals("obfuscateFlowUnexclude")) {
                    this.obfuscateFlowUnexcludeStatement = text4;
                } else if (text3.equals("stringEncryptionExclude")) {
                    this.stringEncryptionExcludeStatement = text4;
                } else if (text3.equals("stringEncryptionUnexclude")) {
                    this.stringEncryptionUnexcludeStatement = text4;
                } else if (text3.equals("exclude")) {
                    this.excludeStatement = text4;
                } else if (text3.equals("unexclude")) {
                    this.unexcludeStatement = text4;
                } else if (text3.equals("accessedByReflection")) {
                    this.accessedByReflectionStatement = text4;
                } else if (text3.equals("accessedByReflectionExclude")) {
                    this.accessedByReflectionExcludeStatement = text4;
                } else if (text3.equals("obfuscateReferencesInclude")) {
                    this.obfuscateReferencesIncludeStatement = text4;
                } else if (text3.equals("obfuscateReferencesExclude")) {
                    this.obfuscateReferencesExcludeStatement = text4;
                } else if (text3.equals("fixedClasses")) {
                    this.fixedClassesStatement = text4;
                } else if (text3.equals("methodParameterChangesInclude")) {
                    this.methodParamChangesIncludeStatement = text4;
                } else if (text3.equals("methodParameterChangesExclude")) {
                    this.methodParamChangesExcludeStatement = text4;
                } else if (text3.equals("obfuscate")) {
                    this.obfuscateStatement = text4;
                }
            }
        }
    }

    public void addUnexclude(Object context) {
        this.unexcludes.add(context);
    }

    public void addOutputArchives(Set set1) {
        this.outputArchives.addAll(set1);
    }

    public String buildZkmScript(String text, boolean flag, boolean flag2, List list1) {
        this.processKeepAttributes();
        StringBuilder stringBuilder = new StringBuilder(1000);
        stringBuilder.append(AbstractMessageLog.buildGeneratedByHeader(text));
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        StringBuilder stringBuilder1 = new StringBuilder();
        if (this.classpathStatement != null) {
            this.mergeTemplateClasspath(stringBuilder1);
        }

        List list2 = this.getLoggedMessages();
        if (list2.size() > 0) {
            StringBuilder stringBuilder2 = new StringBuilder();
            if (this.getMessageCount() > 0) {
                stringBuilder2.append(this.getMessageCount() + " message" + (this.getMessageCount() > 1 ? "s" : ""));
            }

            if (this.getWarningCount() > 0) {
                if (stringBuilder2.length() > 0) {
                    stringBuilder2.append(" and ");
                }

                stringBuilder2.append(this.getWarningCount() + " warning" + (this.getWarningCount() > 1 ? "s" : ""));
            }

            if (this.getErrorCount() > 0) {
                if (stringBuilder2.length() > 0) {
                    stringBuilder2.append(" and ");
                }

                stringBuilder2.append(this.getErrorCount() + " error" + (this.getErrorCount() > 1 ? "s" : ""));
            }

            list1.add(stringBuilder2.toString() + " reported during " + "ProGuard" + " command translation.");
            list1.add("");
            list1.addAll(list2);
            if (flag2) {
                String[] strings = new String[list1.size()];
                list1.toArray(strings);
                stringBuilder.append(ZKMUtils.createCommentBox(false, strings));
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }
        }

        if (flag && (this.verbose || this.baseDirectory != null || this.printUsageFile != null || this.printSeedsFile != null)) {
            StringBuilder stringBuilder4 = new StringBuilder(100);
            StringBuilder stringBuilder5 = new StringBuilder(100);
            stringBuilder5.append("java -jar ZKM.jar ");
            stringBuilder4.append("Some ProGuard options must appear as Zelix KlassMaster command line options as shown below.");
            if (this.verbose) {
                stringBuilder5.append("-v");
                stringBuilder5.append(' ');
            }

            if (this.baseDirectory != null) {
                stringBuilder5.append("-dd " + ProGuardWildcardConverter.quoteIfNeeded(this.baseDirectory) + " ");
            }

            if (this.printUsageFile != null) {
                stringBuilder5.append(
                        "-tl " + (this.printUsageFile.length() > 0 ? ProGuardWildcardConverter.quoteIfNeeded(this.printUsageFile) : "ZKM_TrimLog.txt") + " "
                );
            }

            StringBuilder stringBuilder6;
            String text2;
            if (this.printSeedsFile != null) {
                stringBuilder5.append(
                        "-l " + (this.printSeedsFile.length() > 0 ? ProGuardWildcardConverter.quoteIfNeeded(this.printSeedsFile) : "ZKM_log.txt") + " "
                );
                stringBuilder6 = stringBuilder5;
                text2 = "MyZKMScript.txt";
            } else {
                stringBuilder6 = stringBuilder5;
                text2 = "MyZKMScript.txt";
            }

            stringBuilder6.append(text2);
            String text3 = stringBuilder5.toString();
            String text4 = stringBuilder4.toString();
            stringBuilder.append(ZKMUtils.createCommentBox(new String[]{text4, text3}));
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }

        int statementNameWidth = this.getStatementNameWidth();
        String text5;
        if (stringBuilder1.length() > 0) {
            stringBuilder.append(stringBuilder1);
            text5 = "classpath";
        } else {
            text5 = "classpath";
        }

        StringBuilder stringBuilder3 = stringBuilder;
        SyncIndexedSet syncIndexedSet = this.classpathEntries;
        Integer integer = statementNameWidth;
        String text6 = text5;
        appendQuotedListStatement(text6, integer, syncIndexedSet, stringBuilder3);
        if (this.ignoreMissingReferencesStatement != null) {
            this.mergeTemplateStatement("ignoreMissingReferences", this.ignoreMissingReferencesStatement, this.ignoreMissingReferences, stringBuilder);
        }

        if (!this.ignoreMissingReferences.isEmpty() || this.ignoreMissingReferencesStatement != null) {
            appendAndSeparatedStatement("ignoreMissingReferences", statementNameWidth, this.ignoreMissingReferences, stringBuilder, true);
        }

        appendMapStatement(statementNameWidth, this.openArchives, stringBuilder);
        boolean flag3;
        if (this.removeMethodCallsIncludeStatement == null
                && this.removeMethodCallsExcludeStatement == null
                && this.removeMethodCallsIncludes.isEmpty()
                && this.removeMethodCallsExcludes.isEmpty()) {
            flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
        } else {
            if (this.removeMethodCallsIncludeStatement != null) {
                this.mergeTemplateStatement("removeMethodCallsInclude", this.removeMethodCallsIncludeStatement, this.removeMethodCallsIncludes, stringBuilder);
            }

            if (!this.removeMethodCallsIncludes.isEmpty()) {
                appendAndSeparatedStatement("removeMethodCallsInclude", statementNameWidth, this.removeMethodCallsIncludes, stringBuilder);
            }

            if (this.removeMethodCallsExcludeStatement != null) {
                this.appendTemplateStatement("removeMethodCallsExclude", this.removeMethodCallsExcludeStatement, stringBuilder);
            }

            if (!this.removeMethodCallsExcludes.isEmpty()) {
                this.mergeTemplateStatement("removeMethodCallsExclude", this.removeMethodCallsExcludeStatement, this.removeMethodCallsExcludes, stringBuilder);
            }

            if (!this.dontOptimize) {
                appendLineSeparatedStatement("removeMethodCalls", statementNameWidth, new SyncIndexedSet(), stringBuilder);
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            } else {
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            }
        }

        label348:
        {
            if (flag3) {
                if (this.trimExcludeStatement != null) {
                    this.appendTemplateStatement("trimExclude", this.trimExcludeStatement, stringBuilder);
                    flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
                    break label348;
                }

                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            } else {
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            }

            if (!flag3 && this.trimExcludeStatement != null) {
                this.mergeTemplateStatement("trimExclude", this.trimExcludeStatement, this.trimExcludes, stringBuilder);
            }

            if (this.trimExcludes.size() > 0 && this.dontShrink) {
                this.trimExcludes.add("*.* + /*Exclude everything*/");
            }

            if (this.trimExcludes.size() > 0) {
                appendAndSeparatedStatement("trimExclude", statementNameWidth, this.trimExcludes, stringBuilder);
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            } else {
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            }
        }

        if (flag3 && this.trimUnexcludeStatement != null) {
            this.appendTemplateStatement("trimUnexclude", this.trimUnexcludeStatement, stringBuilder);
        } else if (!this.dontShrink) {
            if (!HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES && this.trimUnexcludeStatement != null) {
                this.mergeTemplateStatement("trimUnexclude", this.trimUnexcludeStatement, this.trimUnexcludes, stringBuilder);
            }

            if (this.trimUnexcludes.size() > 0) {
                appendAndSeparatedStatement("trimUnexclude", statementNameWidth, this.trimUnexcludes, stringBuilder);
            }
        } else if (this.trimUnexcludeStatement != null) {
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append("//Ignoring 'trimUnexclude' statement found in '" + this.templateScriptPath + "' because '" + "-dontshrink" + "' specified.");
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        }

        if (this.trimStatement != null) {
            this.appendTemplateStatement("trim", this.trimStatement, stringBuilder);
        } else if (this.trimExcludes.size() > 0 || !this.dontShrink) {
            appendLineSeparatedStatement("trim", statementNameWidth, this.trimParameters, stringBuilder);
        }

        if (this.stringEncryptionExcludeStatement != null) {
            this.appendTemplateStatement("stringEncryptionExclude", this.stringEncryptionExcludeStatement, stringBuilder);
        }

        if (this.stringEncryptionUnexcludeStatement != null) {
            this.appendTemplateStatement("stringEncryptionUnexclude", this.stringEncryptionUnexcludeStatement, stringBuilder);
        }

        if (this.obfuscateFlowExcludeStatement != null) {
            this.appendTemplateStatement("obfuscateFlowExclude", this.obfuscateFlowExcludeStatement, stringBuilder);
        }

        if (this.obfuscateFlowUnexcludeStatement != null) {
            this.appendTemplateStatement("obfuscateFlowUnexclude", this.obfuscateFlowUnexcludeStatement, stringBuilder);
        }

        if (HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES && this.excludeStatement != null) {
            this.appendTemplateStatement("exclude", this.excludeStatement, stringBuilder);
            flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
        } else {
            if (this.dontObfuscate) {
                this.excludes.add("*.^* + /*Exclude everything*/");
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            } else {
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            }

            if (!flag3 && this.excludeStatement != null) {
                this.mergeTemplateStatement("exclude", this.excludeStatement, this.excludes, stringBuilder);
            }

            if (this.excludes.size() > 0) {
                appendAndSeparatedStatement("exclude", statementNameWidth, this.excludes, stringBuilder);
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            } else {
                flag3 = HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES;
            }
        }

        if (flag3 && this.unexcludeStatement != null) {
            this.appendTemplateStatement("unexclude", this.unexcludeStatement, stringBuilder);
        } else if (!this.dontObfuscate) {
            if (!HiddenOptionFlags.TRANSLATE_PROGUARD_UNEXCLUDES && this.unexcludeStatement != null) {
                this.mergeTemplateStatement("unexclude", this.unexcludeStatement, this.unexcludes, stringBuilder);
            }

            if (this.unexcludes.size() > 0) {
                appendAndSeparatedStatement("unexclude", statementNameWidth, this.unexcludes, stringBuilder);
            }
        }

        if (this.accessedByReflectionStatement != null) {
            this.appendTemplateStatement("accessedByReflection", this.accessedByReflectionStatement, stringBuilder);
        }

        if (this.accessedByReflectionExcludeStatement != null) {
            this.appendTemplateStatement("accessedByReflectionExclude", this.accessedByReflectionExcludeStatement, stringBuilder);
        }

        if (this.obfuscateReferencesIncludeStatement != null) {
            this.appendTemplateStatement("obfuscateReferencesInclude", this.obfuscateReferencesIncludeStatement, stringBuilder);
        }

        if (this.obfuscateReferencesExcludeStatement != null) {
            this.appendTemplateStatement("obfuscateReferencesExclude", this.obfuscateReferencesExcludeStatement, stringBuilder);
        }

        if (this.fixedClassesStatement != null) {
            this.appendTemplateStatement("fixedClasses", this.fixedClassesStatement, stringBuilder);
        }

        if (this.methodParamChangesIncludeStatement != null) {
            this.appendTemplateStatement("methodParameterChangesInclude", this.methodParamChangesIncludeStatement, stringBuilder);
        }

        if (this.methodParamChangesExcludeStatement != null) {
            this.appendTemplateStatement("methodParameterChangesExclude", this.methodParamChangesExcludeStatement, stringBuilder);
        }

        String text7;
        if (this.obfuscateStatement != null) {
            this.appendTemplateStatement("obfuscate", this.obfuscateStatement, stringBuilder);
            text7 = "saveAll";
        } else {
            if (this.applyMappingFile != null) {
                this.obfuscateParameters.add("changeLogFileIn=\"" + this.applyMappingFile + "\"");
            }

            if (this.printMappingFile != null) {
                this.obfuscateParameters.add("changeLogFileOut=\"" + this.printMappingFile + "\"");
            }

            this.obfuscateParameters.add("obfuscateFlow=none //can change from none to light, normal, aggressive or extraAggressive");
            this.obfuscateParameters.add("obfuscateParameters=none //can change from none normal");
            this.obfuscateParameters.add("encryptStringLiterals=none //can change from none to normal, aggressive, flowObfuscate or enhanced");
            this.obfuscateParameters.add("exceptionObfuscation=none //can change from none to light or heavy");
            this.obfuscateParameters.add("autoReflectionHandling=none //can change from none to normal");
            this.obfuscateParameters.add("obfuscateReferences=none //can change from none to normal");
            this.obfuscateParameters.add("randomize=false //can change from false to true");
            if (this.targetPackageName != null) {
                this.obfuscateParameters.add("collapsePackagesWithDefault=\"" + this.targetPackageName + "\"");
            }

            if (this.overloadAggressively) {
                this.obfuscateParameters.add("aggressiveMethodRenaming=true");
            }

            if (this.dontPreverify) {
                this.obfuscateParameters.add("preverify=false");
            }

            if (this.dontUseMixedCaseClassNames) {
                this.obfuscateParameters.add("mixedCaseClassNames=false");
            } else {
                this.obfuscateParameters.add("mixedCaseClassNames=ifInArchive");
            }

            this.obfuscateParameters.add("keepBalancedLocks=true");
            if (this.packageObfuscationDictionary != null && this.packageObfuscationDictionary.length() > 0) {
                this.obfuscateParameters.add("newPackageNameFile=\"" + this.packageObfuscationDictionary + '"');
            }

            if (this.classObfuscationDictionary != null && this.classObfuscationDictionary.length() > 0) {
                this.obfuscateParameters.add("newClassNameFile=\"" + this.classObfuscationDictionary + '"');
            }

            if (this.obfuscationDictionary != null && this.obfuscationDictionary.length() > 0) {
                this.obfuscateParameters.add("newFieldNameFile=\"" + this.obfuscationDictionary + '"');
                this.obfuscateParameters.add("newMethodNameFile=\"" + this.obfuscationDictionary + '"');
            }

            appendLineSeparatedStatement("obfuscate", statementNameWidth, this.obfuscateParameters, stringBuilder);
            text7 = "saveAll";
        }

        appendQuotedListStatement(text7, "archiveCompression=all", statementNameWidth, this.outputArchives, stringBuilder);
        return stringBuilder.toString();
    }

    public String getPrintUsageFile() {
        return this.printUsageFile;
    }

    public void setPrintUsage(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.printUsageFile != null && !this.printUsageFile.equals(text2)) {
            this.logWarning("More than one value for ProGuard '-printusage'. '" + text2 + "' replacing '" + this.printUsageFile + "'.");
        }

        if (text2 != null && text2.length() > 0) {
            this.printUsageFile = text2;
        }
    }

    public String findOutputDirectory(Set set1) {
        if (this.baseDirectory != null) {
            set1.add(this.getBaseDirectory());
            return this.getBaseDirectory();
        }

        if (this.printSeedsFile != null) {
            String parent = new File(this.printSeedsFile).getParent();
            if (parent != null && parent.length() > 0) {
                set1.add(parent);
            }

            return parent;
        } else if (this.printMappingFile != null && this.printMappingFile.trim().length() > 0) {
            String parent2 = new File(this.printMappingFile).getParent();
            if (parent2 != null && parent2.length() > 0) {
                set1.add(parent2);
            }

            return parent2;
        } else if (this.printUsageFile != null) {
            String parent3 = new File(this.printUsageFile).getParent();
            if (parent3 != null && parent3.length() > 0) {
                set1.add(parent3);
            }

            return parent3;
        } else {
            return null;
        }
    }

    public void setApplyMapping(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.applyMappingFile != null && !this.applyMappingFile.equals(text2)) {
            this.logWarning("More than one value for ProGuard '-applymapping'. '" + text2 + "' replacing '" + this.applyMappingFile + "'.");
        }

        this.applyMappingFile = text2;
    }

    public void setPackageObfuscationDictionary(String text) {
        String text2 = text;
        text2 = text2.trim();
        if (this.packageObfuscationDictionary != null && !this.packageObfuscationDictionary.equals(text2)) {
            this.logWarning(
                    "More than one value for ProGuard '-packageobfuscationdictionary'. '" + text2 + "' replacing '" + this.packageObfuscationDictionary + "'."
            );
        }

        if (text2 != null && text2.length() > 0) {
            this.packageObfuscationDictionary = text2;
        }
    }

    public void processKeepAttributes() {
        Iterator iterator = this.keepAttributePatterns.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            Iterator iterator1 = Attribute.ATTRIBUTE_NAME_FLAGS.entrySet().iterator();

            while (iterator1.hasNext()) {
                Entry entry = (Entry) iterator1.next();
                if (((String) entry.getKey()).matches(text)) {
                    this.keptAttributesMask = this.keptAttributesMask | (Integer) entry.getValue();
                }
            }
        }

        if ((this.keptAttributesMask & DEPRECATED_MASK) == DEPRECATED_MASK) {
            this.trimParameters.add("deleteDeprecatedAttributes=false");
        } else {
            this.trimParameters.add("deleteDeprecatedAttributes=true");
        }

        if ((this.keptAttributesMask & SOURCE_FILE_MASK) == 0) {
            this.trimParameters.add("deleteSourceFileAttributes=true");
        } else {
            this.trimParameters.add("deleteSourceFileAttributes=false //defaults to false");
        }

        if ((this.keptAttributesMask & ANNOTATION_ATTRIBUTES_MASK) != ANNOTATION_ATTRIBUTES_MASK) {
            this.trimParameters.add("deleteAnnotationAttributes=true");
        } else {
            this.trimParameters.add("deleteAnnotationAttributes=false");
        }

        if ((this.keptAttributesMask & EXCEPTIONS_MASK) == 0) {
            this.trimParameters.add("deleteExceptionAttributes=true");
        } else {
            this.trimParameters.add("deleteExceptionAttributes=false //defaults to false");
        }

        this.trimParameters.add("//deleteUnknownAttributes=true");
        if ((this.keptAttributesMask & LINE_NUMBER_TABLE_MASK) == LINE_NUMBER_TABLE_MASK) {
            this.obfuscateParameters.add("lineNumbers=keep //can specify delete, scramble or keep");
        }

        if ((this.keptAttributesMask & SIGNATURE_MASK) == SIGNATURE_MASK) {
            if ((this.keptAttributesMask & GENERICS_ATTRIBUTES_MASK) != GENERICS_ATTRIBUTES_MASK) {
                this.logMessage(
                        "'keepGenericsInfo' set to default to 'true' however both 'LocalVariableTypeTable' and 'Bridge' attributes were not specified to be retained."
                );
            }
        } else {
            this.obfuscateParameters.add("keepGenericsInfo=false");
        }

        if ((this.keptAttributesMask & INNER_CLASS_INFO_MASK) == INNER_CLASS_INFO_MASK) {
            this.obfuscateParameters.add("keepInnerClassInfo=true");
        } else {
            if ((this.keptAttributesMask & INNER_CLASSES_MASK) == INNER_CLASSES_MASK && (this.keptAttributesMask & ENCLOSING_METHOD_MASK) != ENCLOSING_METHOD_MASK
            ) {
                this.logWarning("'keepInnerClassInfo' set to 'false' because 'EnclosingMethod' attribute not retained.");
            }

            this.obfuscateParameters.add("keepInnerClassInfo=false");
        }

        if ((this.keptAttributesMask & LOCAL_VARIABLE_TABLE_MASK) == LOCAL_VARIABLE_TABLE_MASK) {
            String text2 = " //can specify delete, keepVisibleMethodParameters, keepVisibleMethodParametersIfNotObfuscated, keepMethodParametersIfNotObfuscated, obfuscate or keep";
            if (this.keepParameterNames) {
                this.obfuscateParameters.add("localVariables=keepMethodParametersIfNotObfuscated" + text2);
            } else {
                this.obfuscateParameters.add("localVariables=keep" + text2);
            }
        } else if (this.keepParameterNames) {
            this.obfuscateParameters.add("localVariables=keepMethodParametersIfNotObfuscated");
        }

        if ((this.keptAttributesMask & METHOD_PARAMETERS_MASK) == 0) {
            String text3 = " //can specify delete, keepVisible, keepVisibleIfNotObfuscated, keepIfNotObfuscated, obfuscate or keep";
            if (this.keepParameterNames) {
                this.obfuscateParameters.add("methodParameters=keepIfNotObfuscated" + text3);
            } else {
                this.obfuscateParameters.add("methodParameters=keepVisibleIfNotObfuscated" + text3);
            }
        } else {
            this.obfuscateParameters.add("methodParameters=keep");
        }
    }

    public String getBaseDirectory() {
        return this.baseDirectory;
    }

    public void setBaseDirectory(String text) {
        this.baseDirectory = text;
    }

    public void mergeTemplateStatement(String text, String text2, SyncIndexedSet syncIndexedSet,
            StringBuilder stringBuilder) {
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        stringBuilder.append("//Appending '" + text + "' statement found in '" + this.templateScriptPath + "'");
        stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
        StringTokenizer stringTokenizer = new StringTokenizer(text2);
        if (stringTokenizer.hasMoreTokens()) {
            String text3 = stringTokenizer.nextToken();
            if (text3.equals(text)) {
                StringBuilder stringBuilder1 = new StringBuilder();

                while (stringTokenizer.hasMoreTokens()) {
                    text3 = stringTokenizer.nextToken();
                    if (text3.equals("and")) {
                        if (stringBuilder1.length() > 0) {
                            syncIndexedSet.add(stringBuilder1.toString());
                            stringBuilder1.setLength(0);
                        }
                    } else {
                        if (text3.endsWith(";")) {
                            if (text3.length() > 1) {
                                if (stringBuilder1.length() > 0) {
                                    stringBuilder1.append(' ');
                                }

                                stringBuilder1.append(text3.substring(0, text3.length() - 1));
                            }

                            syncIndexedSet.add(stringBuilder1.toString());
                            break;
                        }

                        if (stringBuilder1.length() > 0) {
                            stringBuilder1.append(' ');
                        }

                        stringBuilder1.append(text3);
                    }
                }
            }
        }
    }

    public void setKeepParameterNames() {
        this.keepParameterNames = true;
    }

    public void setDontObfuscate() {
        this.dontObfuscate = true;
    }

    public void addExclude(Object context) {
        this.excludes.add(context);
    }

    public void addOpenArchive(Object context, Object context2) {
        this.openArchives.put(context, context2);
    }

    public void addRemoveMethodCallsExclude(Object context) {
        this.removeMethodCallsExcludes.add(context);
    }

    public void setOverloadAggressively() {
        this.overloadAggressively = true;
    }

    public String getPrintSeedsFile() {
        return this.printSeedsFile;
    }

    public int getStatementNameWidth() {
        if (this.removeMethodCallsIncludes != null && !this.removeMethodCallsIncludes.isEmpty()) {
            return "removeMethodCallsInclude".length() + 2;
        }

        if (this.removeMethodCallsExcludes != null && !this.removeMethodCallsExcludes.isEmpty()) {
            return "removeMethodCallsExclude".length() + 2;
        }

        String text;
        if (this.ignoreMissingReferences != null) {
            if (!this.ignoreMissingReferences.isEmpty()) {
                return "ignoreMissingReferences".length() + 2;
            }

            text = "trimUnexclude";
        } else {
            text = "trimUnexclude";
        }

        return text.length() + 2;
    }
}
