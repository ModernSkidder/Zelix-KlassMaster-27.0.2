package com.zelix.klassmaster.proguard;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.AssertionFailedException;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigParseException;
import com.zelix.klassmaster.proguard.config.parser.ProGuardConfigParser;
import com.zelix.klassmaster.proguard.config.parser.ast.ASTBomClause;
import com.zelix.klassmaster.util.*;

import java.io.*;
import java.util.*;

public class ProGuardInputTranslator {
    private static int[] optionPositions;

    static {
        t();
    }

    private ProGuardInputTranslator() {}

    public static String loadZkmScriptTemplate(ObservableHolder observableHolder, String text,
            Set set1) throws ZKMException, IOException {
        String text2 = HiddenOptionFlags.SCRIPT_ENCODING != null ? HiddenOptionFlags.SCRIPT_ENCODING : ZKMFileUtils.DEFAULT_ENCODING;
        if (HiddenOptionFlags.DEFAULT_DIR != null) {
            set1.add(HiddenOptionFlags.DEFAULT_DIR);
            String text3 = readZkmScriptInDir(HiddenOptionFlags.DEFAULT_DIR, text2, observableHolder);
            if (text3 != null) {
                return text3;
            }
        }

        Set set2;
        String text4;
        if (text != null) {
            set1.add(text);
            String text5 = readZkmScriptInDir(text, text2, observableHolder);
            if (text5 != null) {
                return text5;
            }

            set2 = set1;
            text4 = ZKMFileUtils.USER_DIR;
        } else {
            set2 = set1;
            text4 = ZKMFileUtils.USER_DIR;
        }

        set2.add(text4);
        String text6 = readZkmScriptInDir(ZKMFileUtils.USER_DIR, text2, observableHolder);
        return text6 != null ? text6 : null;
    }

    public static String readZkmScriptInDir(String text, String text2,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        File file1 = new File(text, "ZKMScript.txt");
        if (file1.exists() && !file1.isDirectory()) {
            observableHolder.setValue(file1.getAbsolutePath());
            LineCommentStripper lineCommentStripper = new LineCommentStripper();
            String text3 = ZKMFileUtils.readFileTransformed(file1, text2, lineCommentStripper);
            int index = text3.indexOf("/*");
            if (index > -1) {
                StringBuilder stringBuilder = new StringBuilder();

                while (index > -1) {
                    stringBuilder.append(text3.substring(0, index));
                    int index2 = text3.indexOf("*/", index + 2);
                    if (index2 > -1) {
                        text3 = text3.substring(index2 + 2);
                        index = text3.indexOf("/*");
                    } else {
                        index = -1;
                    }
                }

                stringBuilder.append(text3);
                return stringBuilder.toString();
            } else {
                return text3;
            }
        } else {
            return null;
        }
    }

    public static int findLastFileOptionEnd(String text, int value,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        int index = findNextFileOptionEnd(text, value, observableHolder);
        boolean flag = true;

        while (index > 0 && flag) {
            int bc = ZKMStringUtils.skipWhitespace(text, index);
            if (bc != -1 && text.charAt(bc) == '-') {
                index = findNextFileOptionEnd(text, index, observableHolder);
            } else {
                flag = false;
            }
        }

        return index;
    }

    public static String translateToZkmScript(final String s,
            final Properties properties) throws ZKMException, IOException {
        final ObservableHolder observableHolder = new ObservableHolder();
        final StringWriter out = new StringWriter();
        final ObservableHolder observableHolder2 = new ObservableHolder();
        final File writeStringToTempFile = ZKMFileUtils.writeStringToTempFile(s, observableHolder2);
        if (!observableHolder2.isValueNull()) {
            return (String) observableHolder2.getValue();
        }
        try {
            return parseConfigFile(writeStringToTempFile, new PrintWriter(out), observableHolder, properties).buildZkmScript("ProGuardInputTranslator", true, true, new ArrayList());
        } catch (final AssertionFailedException exception) {
            throw exception;
        } catch (final Throwable t) {
            out.flush();
            final String message2 = out.toString();
            final File file = new File("ZKM_PG_log.txt");
            PrintWriter printWriter = null;
            String message3;
            try {
                message3 = "ERROR: Error while translating input from ProGuard to Zelix KlassMaster format : '" + t.getMessage() + "' (B)";
                printWriter = new PrintWriter(new FileWriter(file));
                printWriter.println(message2);
                printWriter.println(message3);
                message3 = message3 + ZKMAssert.lineSeparator + "See '" + file.getAbsolutePath() + "' for more detail. Any error message line numbers will refer to the content appearing two lines after the '" + "Expanded and preprocessed ProGuard style input" + "' line.";
                printWriter.flush();
                printWriter.close();
            } catch (final IOException exception2) {
                message3 = "ERROR: Error while translating input from ProGuard to Zelix KlassMaster format : '" + t.getMessage() + "' (C)";
            } finally {
                if (printWriter != null) {
                    printWriter.close();
                }
            }
            return message3;
        } finally {
            try {
                out.close();
            } catch (final IOException exception3) {}
            try {
                if (observableHolder.getValue() != null) {
                    ((Reader) observableHolder.getValue()).close();
                }
            } catch (final IOException exception4) {}
        }
    }

    public static void t() {
        optionPositions = null;
    }

    public static String expandIncludes(String text, Properties properties1, Properties properties2,
            ObjectStack objectStack, Map map1, PrintWriter printWriter) throws ProGuardIncludeException, IOException {
        StringBuilder stringBuilder = new StringBuilder();
        int count = 0;

        for (int i = text.indexOf("-include"); i > -1; i = text.indexOf("-include", count)) {
            String text2;
            int bf;
            String text3;
            if (i - 1 > count) {
                String text4 = text.substring(count, i);
                stringBuilder.append(text4);
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                text2 = text;
                bf = i;
                text3 = "-include";
            } else {
                text2 = text;
                bf = i;
                text3 = "-include";
            }

            int be = ZKMStringUtils.skipWhitespace(text2, bf + text3.length());
            if (be == -1) {
                throw new ProGuardIncludeException("No contents for '-include' in file '" + ((File) objectStack.peek()).getAbsolutePath() + "'");
            }

            int bc = be;
            char bd = text.charAt(bc);
            boolean flag = false;

            for (boolean whitespace = Character.isWhitespace(bd); !whitespace || bd == ' ' && flag; whitespace = Character.isWhitespace(bd)) {
                if (bd == '"') {
                    flag = !flag;
                }

                bd = text.charAt(++bc);
            }

            String text5 = text.substring(be, bc);
            if (text5.startsWith("\"") && text5.endsWith("\"")) {
                text5 = text5.substring(1, text5.length() - 1);
            }

            if (text5.indexOf("\"") > -1) {
                throw new ProGuardIncludeException(
                        "Broken string literal in '-include' in file '" + ((File) objectStack.peek()).getAbsolutePath() + "' : '" + text5 + "'"
                );
            }

            String text6 = readIncludeFile(text5, properties1, properties2, objectStack, map1, printWriter);
            stringBuilder.append(text6);
            if (!text6.endsWith(HiddenOptionFlags.LINE_SEPARATOR)) {
                stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            }

            count = bc + 1;
        }

        stringBuilder.append(text.substring(count, text.length()));
        return stringBuilder.toString();
    }

    public static String readIncludeFile(final String pathname, final Properties properties,
            final Properties properties2, final ObjectStack objectStack, final Map map,
            final PrintWriter printWriter) throws ProGuardIncludeException, IOException {
        final StringBuilder sb = new StringBuilder();
        final StringBuilder sb2 = new StringBuilder();
        BufferedReader bufferedReader = null;
        final File file = new File(pathname);
        printWriter.println("Expanding '-include' '" + file.getAbsolutePath() + "'");
        try {
            if (objectStack.search(file) > -1) {
                throw new ProGuardIncludeException("Recursive '-include' of file '" + file.getAbsolutePath() + "' in file '" + ((File) objectStack.peek()).getAbsolutePath() + "'");
            }
            objectStack.push(file);
            try {
                bufferedReader = new BufferedReader(new FileReader(file));
            } catch (final IOException exception) {
                throw new ProGuardIncludeException("File error while processing '-include' of file '" + file.getAbsolutePath() + "'" + ((objectStack.size() > 1) ? (" in file '" + ((File) objectStack.peekAt(1)).getAbsolutePath() + "'") : "") + " : '" + exception.getMessage() + "'");
            }
            String text;
            while ((text = bufferedReader.readLine()) != null) {
                sb.append(text);
                sb.append(HiddenOptionFlags.LINE_SEPARATOR);
                final int index = text.indexOf("#");
                if (index > -1) {
                    text = text.substring(0, index);
                }
                final String trim = text.trim();
                if (trim.length() > 0) {
                    sb2.append(trim);
                    sb2.append(HiddenOptionFlags.LINE_SEPARATOR);
                }
            }
            try {
                bufferedReader.close();
            } catch (final IOException exception2) {}
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (final IOException exception3) {}
            }
        }
        map.put(file, sb.toString());
        final String expandIncludes = expandIncludes(substituteProperties(sb2.toString(), properties, properties2), properties, properties2, objectStack, map, printWriter);
        final File file2 = (File) objectStack.pop();
        return expandIncludes;
    }

    public static boolean isQuoteTerminator(int value) {
        return value == 40 || value == 13 || value == 10 || value == SystemEnvironmentConstants.PATH_SEPARATOR_CHAR;
    }

    public static int findNextFileOptionEnd(String text, Integer integer,
            ObservableHolder observableHolder) throws ZKMException, IOException {
        int[] array = new int[ProGuardOptionNames.FILE_ARG_OPTIONS.length];

        for (int i = 0; i < array.length; i++) {
            array[i] = text.indexOf(ProGuardOptionNames.FILE_ARG_OPTIONS[i], integer);
        }

        int bd = -1;

        for (int i = 0; i < array.length; i++) {
            if (array[i] > -1 && (bd == -1 || array[i] < bd)) {
                bd = array[i];
                observableHolder.setValue(ProGuardOptionNames.FILE_ARG_OPTIONS[i]);
            }
        }

        return bd > -1 ? bd + ((String) observableHolder.getValue()).length() : bd;
    }

    public static int[] getOptionPositions() {
        return optionPositions;
    }

    public static String substituteProperties(String text, Properties properties1, Properties properties2) {
        StringBuilder stringBuilder = new StringBuilder((int) (text.length() * 1.5));
        int value = 0;
        int bd = text.indexOf("<", 0);

        while (true) {
            int value2 = bd;
            if (bd <= -1) {
                stringBuilder.append(text.substring(value));
                return stringBuilder.toString();
            }

            stringBuilder.append(text.substring(value, value2));
            int bc = text.indexOf(">", value2 + "<".length());
            if (bc > -1 && bc > value2 + "<".length()) {
                String text2 = text.substring(value2 + "<".length(), bc);
                String property = null;
                if (properties1 != null) {
                    property = properties1.getProperty(text2);
                }

                if (property == null) {
                    property = properties2.getProperty(text2);
                }

                if (property != null) {
                    stringBuilder.append(property);
                    value = bc + ">".length();
                } else {
                    stringBuilder.append("<");
                    value = value2 + "<".length();
                }
            } else {
                stringBuilder.append("<");
                value = value2 + "<".length();
            }

            bd = text.indexOf("<", value);
        }
    }

    public static String quoteFileArguments(String text) throws ZKMException, IOException {
        int count = text.length();
        StringBuilder stringBuilder = new StringBuilder();
        int value = 0;
        ObservableHolder observableHolder = new ObservableHolder();

        for (int i = findLastFileOptionEnd(text, 0, observableHolder); i > -1; i = findLastFileOptionEnd(text, value, observableHolder)) {
            String text2 = text.substring(value, i).trim();
            stringBuilder.append(text.substring(value, i));
            int bd = ZKMStringUtils.skipWhitespace(text, i);
            if (bd == -1) {
                value = count;
                break;
            }

            stringBuilder.append(text.substring(i, bd));
            int be = bd;
            char bf = text.charAt(be);
            char bg = 0;
            if (text.length() > be + 1) {
                bg = text.charAt(be + 1);
            }

            if (bf == '\'') {
                bf = '"';
            }

            boolean flag = false;
            boolean flag2 = true;

            while (be < count && (!Character.isWhitespace(bf) || bf == ' ' && flag)) {
                if (bf == '"' && !isQuoteTerminator(bg)) {
                    flag = !flag;
                }

                if (flag2) {
                    char bh = stringBuilder.charAt(stringBuilder.length() - 1);
                    if (bf != '"' && bh != '"' && bh != ')') {
                        stringBuilder.append("\"");
                        flag = true;
                    }

                    flag2 = false;
                }

                if (bf != SystemEnvironmentConstants.PATH_SEPARATOR_CHAR && bf != ',' && bf != '(' && bf != ')') {
                    if (bf == '"' && !flag) {
                        flag2 = true;
                    }

                    if (bf != '"' || !isQuoteTerminator(bg) || text2.equals("-flattenpackagehierarchy") && stringBuilder.charAt(stringBuilder.length() - 1) == '"'
                    ) {
                        stringBuilder.append(bf);
                    }
                } else {
                    if (stringBuilder.charAt(stringBuilder.length() - 1) != '"' && flag) {
                        stringBuilder.append("\"");
                    }

                    flag = false;
                    stringBuilder.append(bf == SystemEnvironmentConstants.PATH_SEPARATOR_CHAR ? "~" : bf);
                    flag2 = true;
                }

                if (++be < count) {
                    bf = text.charAt(be);
                    if (bf == '\'') {
                        bf = '"';
                    }
                }

                if (text.length() > be + 1) {
                    bg = text.charAt(be + 1);
                }
            }

            if (stringBuilder.charAt(stringBuilder.length() - 1) != '"' && stringBuilder.charAt(stringBuilder.length() - 1) != ')') {
                stringBuilder.append("\"");
            }

            value = be;
        }

        stringBuilder.append(text.substring(value, count));
        return stringBuilder.toString();
    }

    public static void exitWithError(String message, String text, PrintWriter printWriter) {
        PrintStream printStream;
        if (printWriter != null) {
            printWriter.println(message);
            printWriter.close();
            printStream = System.err;
        } else {
            printStream = System.err;
        }

        printStream.println(message);
        System.err.println("See '" + text + "' for more detail.");
        System.exit(1);
    }

    public static ProGuardConfigTranslator parseConfigFile(File file1, PrintWriter printWriter,
            ObservableHolder observableHolder,
            Properties properties1) throws ZKMException, ProGuardConfigParseException, IOException {
        OrderedIndexedMap orderedIndexedMap = new OrderedIndexedMap();
        printWriter.println("");
        printWriter.println("Temporary input file '" + file1.getAbsolutePath() + "' contents.");
        printWriter.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
        printWriter.println(ZKMFileUtils.readFileAsString(file1));
        printWriter.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
        printWriter.println("");
        String text = quoteFileArguments(
                readIncludeFile(file1.getAbsolutePath(), properties1, System.getProperties(), new ObjectStack(), orderedIndexedMap, printWriter)
        );
        printWriter.println("");
        printWriter.println("Expanded and preprocessed ProGuard style input. Any line numbers in error messages will refer to this content.");
        printWriter.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
        printWriter.println(text.replace('~', ZKMFileUtils.PATH_SEPARATOR_CHAR));
        printWriter.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
        StringReader stringReader = new StringReader(text);
        observableHolder.setValue(stringReader);
        ASTBomClause bomClause = (ASTBomClause) new ProGuardConfigParser(stringReader).BomClause();
        ProGuardConfigTranslator proGuardConfigTranslator = new ProGuardConfigTranslator(printWriter);
        bomClause.translate(null, proGuardConfigTranslator);
        return proGuardConfigTranslator;
    }

    public static String translateCommandLine(String[] strings, Properties properties1,
            ObservableHolder observableHolder, ObservableHolder observableHolder1, ObservableHolder observableHolder2,
            BooleanFlag booleanFlag, String text, PrintWriter printWriter,
            boolean flag) throws ZKMException, IOException {
        printWriter.println("");
        printWriter.println("Raw input");
        printWriter.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");

        for (int i = 0; i < strings.length; i++) {
            printWriter.println(strings[i]);
        }

        printWriter.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=");
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < strings.length; i++) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(" ");
            }

            if (strings[i].length() > 0 && strings[i].charAt(0) == '@') {
                stringBuilder.append("-include");
                stringBuilder.append(" ");
                stringBuilder.append(strings[i].substring(1));
            } else {
                stringBuilder.append(strings[i]);
            }
        }

        ObservableHolder observableHolder3 = new ObservableHolder();
        File file1 = ZKMFileUtils.writeStringToTempFile(stringBuilder.toString(), observableHolder3);
        if (file1 == null) {
            String text2 = "ERROR: Error while attempting to create temporary file (A) : '" + (String) observableHolder3.getValue() + "'.";
            if (!flag) {
                throw new RuntimeException(text2);
            }

            exitWithError(text2, text, printWriter);
        }

        ObservableHolder observableHolder4 = new ObservableHolder();
        ProGuardConfigTranslator proGuardConfigTranslator = null;

        try {
            proGuardConfigTranslator = parseConfigFile(file1, printWriter, observableHolder4, properties1);
        } catch (AssertionFailedException assertionFailedException) {
            throw assertionFailedException;
        } catch (Throwable throwable) {
            String text3 = "ERROR: Error while translating input from ProGuard to Zelix KlassMaster format : '"
                    + (throwable.getMessage() != null ? throwable.getMessage() : throwable)
                    + "' (A)'. See '"
                    + text
                    + "' for more detail.";
            if (!flag) {
                throw new RuntimeException(text3);
            }

            exitWithError(text3, text, printWriter);
        } finally {
            try {
                if (observableHolder4.getValue() != null) {
                    ((Reader) observableHolder4.getValue()).close();
                }
            } catch (IOException iOException) {}
        }

        String text4 = null;
        ObservableHolder observableHolder5 = new ObservableHolder();
        HashSet hashSet = ZKMUtils.createHashSet(13);
        String text5 = proGuardConfigTranslator.findOutputDirectory(hashSet);
        String text6 = ProGuardConfigTranslator.resolveZkmLogDir(text5);
        System.setProperty("ZKM_LOG_DIR", text6);
        System.setProperty("PROGUARD_LOG_DIR", proGuardConfigTranslator.getProGuardLogDir());
        System.setProperty("PROGUARD_SAVE_DIR", proGuardConfigTranslator.getSaveDirectory());

        try {
            text4 = loadZkmScriptTemplate(observableHolder5, text5, hashSet);
        } catch (IOException iOException1) {
            String text7 = "FILE ERROR: Error while attempting to open and read : '"
                    + (observableHolder5.isValueNull() ? "ZKMScript.txt" : new File((String) observableHolder5.getValue(), "ZKMScript.txt").getAbsolutePath())
                    + "' : '"
                    + iOException1.getMessage();
            if (!flag) {
                throw new RuntimeException(text7);
            }

            exitWithError(text7, text, printWriter);
        }

        String text8 = "Searched for 'ZKMScript.txt' in : " + ZKMUtils.toQuotedListString(hashSet);
        proGuardConfigTranslator.logMessage(text8);
        if (text4 != null && text4.length() > 0) {
            proGuardConfigTranslator.loadTemplateStatements(text4, (String) observableHolder5.getValue());
        }

        String text9 = proGuardConfigTranslator.buildZkmScript("ProGuardInputTranslator", true, true, new ArrayList());
        observableHolder.setValue(proGuardConfigTranslator.getPrintSeedsFile());
        observableHolder1.setValue(proGuardConfigTranslator.getPrintUsageFile());
        observableHolder2.setValue(proGuardConfigTranslator.getBaseDirectory());
        booleanFlag.setValue(proGuardConfigTranslator.isVerbose());
        observableHolder3.setValue(null);
        File file2 = ZKMFileUtils.writeStringToTempFile(text9, observableHolder3);
        if (file2 == null) {
            String text10 = "ERROR: Error while attempting to create temporary file (B) : '" + (String) observableHolder3.getValue() + "'.";
            if (!flag) {
                throw new RuntimeException(text10);
            }

            exitWithError(text10, text, printWriter);
        }

        return file2.getAbsolutePath();
    }
}
