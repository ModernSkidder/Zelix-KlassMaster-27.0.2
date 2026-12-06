package com.zelix;

import com.zelix.klassmaster.changelog.ChangeLogMapping;
import com.zelix.klassmaster.changelog.ChangeLogMethodEntry;
import com.zelix.klassmaster.changelog.LineSeparatorHolder;
import com.zelix.klassmaster.changelog.parser.ChangeLogParseException;
import com.zelix.klassmaster.changelog.parser.ChangeLogParser;
import com.zelix.klassmaster.changelog.parser.ChangeLogSimpleNode;
import com.zelix.klassmaster.changelog.parser.ChangeLogTokenMgrError;
import com.zelix.klassmaster.script.ScriptEnvironment;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class ZKMChangeLog extends LineSeparatorHolder {
    public int baselineFatalErrorCount;
    public int baselineWarningCount;
    public int baselineErrorCount;
    public int baselineMessageCount;
    public ChangeLogMapping changeLogMapping;
    public ScriptEnvironment scriptEnvironment = new ScriptEnvironment(
            null, null, "ZKM_log1.txt", (String) null, (String) null, (String) null, (String) null, (String) null, (String) null
    );
    public String logFileName;

    public ZKMChangeLog(String text) throws Exception {
        this.scriptEnvironment.clearLoggedMessages();
        this.logFileName = text;
        this.recordLogCounts();
        this.parseChangeLog();
        this.reportNewLogErrors();
    }

    public List getOldClassNames() {
        try {
            return this.toDottedNames(this.changeLogMapping.getOldClassNames());
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldTypeName(String text) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New type name must not be null.");
            }

            String text2 = this.changeLogMapping.toOriginalTypeName(text);
            return text2 == null ? text : ZKMUtils.slashesToDots(text2);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getNewFieldName(String text, String text2, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            if (this.changeLogMapping.hasClassMapping(text)) {
                if (this.changeLogMapping.containsFieldMapping(text, text2, text3)) {
                    this.recordLogCounts();
                    String newFieldName = this.changeLogMapping.getNewFieldName(text, text2, text3);
                    this.reportNewLogErrors();
                    return newFieldName == null ? text2 : newFieldName;
                }
                return text2;
            }
            return text2;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void recordLogCounts() {
        this.baselineMessageCount = this.scriptEnvironment.getMessageCount();
        this.baselineWarningCount = this.scriptEnvironment.getWarningCount();
        this.baselineErrorCount = this.scriptEnvironment.getErrorCount();
        this.baselineFatalErrorCount = this.scriptEnvironment.getSeriousErrorCount();
    }

    public String getNewPackageName(String text) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New class name must not be null.");
            }

            String newPackageName = this.changeLogMapping.getNewPackageName(text);
            return newPackageName == null ? text : ZKMUtils.slashesToDots(newPackageName);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public List getOldMethodSignaturesForClass(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Old class name must not be null.");
        }
        return this.changeLogMapping.listMethodEntries(text);
    }

    public boolean isOldFieldPresent(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            if (this.changeLogMapping.hasClassMapping(text)) {
                int index = text2.indexOf(" ");
                if (index > 0 && index < text2.length() - 1) {
                    String text3 = text2.substring(0, index);
                    String text4 = text2.substring(index + 1);
                    return this.isOldFieldPresent(text, text4, text3);
                }
                throw new IllegalArgumentException("'" + text2 + "' is not a valid field signature");
            }
            return false;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public ChangeLogMethodEntry parseMethodSignature(String text) {
        String text2 = text;
        text2 = text2.trim();
        int index = text2.indexOf(" ");
        if (index <= -1) {
            throw new IllegalArgumentException("'" + text2 + "' is not a valid method signature (1)");
        }

        String text3 = text2.substring(0, index);
        String text4 = text2.substring(index + 1);
        text4 = text4.trim();
        int index2 = text4.indexOf("(");
        if (index2 <= 0) {
            throw new IllegalArgumentException("'" + text2 + "' is not a valid method signature (2)");
        }

        String text5 = text4.substring(0, index2);
        int bc = text4.indexOf(")", index2);
        if (bc <= -1) {
            throw new IllegalArgumentException("'" + text2 + "' is not a valid method signature (3)");
        }

        text4 = text4.substring(index2 + 1, bc);
        ArrayList arrayList = new ArrayList();
        StringTokenizer stringTokenizer = new StringTokenizer(text4, ",");

        while (stringTokenizer.hasMoreTokens()) {
            arrayList.add(stringTokenizer.nextToken().trim());
        }

        String[] strings = new String[arrayList.size()];
        strings = ((java.lang.String[]) (arrayList.toArray(strings)));
        return new ChangeLogMethodEntry(this, text3, text5, strings);
    }

    public String getNewMethodSignature(String text, String text2, String[] strings, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            if (text2 == null) {
                throw new IllegalArgumentException("Old method name must not be null.");
            }

            if (text3 == null) {
                throw new IllegalArgumentException("Old method return type must not be null.");
            }

            ChangeLogMethodEntry changeLogMethodEntry = new ChangeLogMethodEntry(this, text3, text2, strings);
            if (this.changeLogMapping.hasClassMapping(text)) {
                if (this.changeLogMapping.containsMethodMapping(text, text2, strings, text3)) {
                    this.recordLogCounts();
                    String text4 = this.changeLogMapping.describeNewMethod(text, text2, strings, text3);
                    this.reportNewLogErrors();
                    return text4 == null ? changeLogMethodEntry.getSignatureString() : text4;
                }
                return changeLogMethodEntry.getSignatureString();
            }
            return changeLogMethodEntry.getSignatureString();
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void reportNewLogErrors() {
        boolean flag = false;
        boolean flag2 = false;
        int index;
        if (this.baselineFatalErrorCount >= this.scriptEnvironment.getSeriousErrorCount() && this.baselineErrorCount >= this.scriptEnvironment.getErrorCount()) {
            index = this.baselineWarningCount;
        } else {
            flag = true;
            flag2 = true;
            index = this.baselineWarningCount;
        }

        if (index < this.scriptEnvironment.getWarningCount() || this.baselineMessageCount < this.scriptEnvironment.getMessageCount()) {
            flag2 = true;
        }

        if (flag2) {
            System.err.println(this.scriptEnvironment.getLoggedMessagesText());
        }

        if (flag) {
            System.exit(1);
        }
    }

    public String getNewFieldName(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }
            int index = text2.indexOf(" ");
            if (index > 0 && index < text2.length() - 1) {
                String text3 = text2.substring(0, index);
                String text4 = text2.substring(index + 1);
                return this.changeLogMapping.hasClassMapping(text) ? this.getNewFieldName(text, text4, text3) : text4;
            }
            throw new IllegalArgumentException("'" + text2 + "' is not a valid field signature");
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldClassName(String text) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New class name must not be null.");
            }

            String originalClassName = this.changeLogMapping.getOriginalClassName(text);
            return originalClassName == null ? text : ZKMUtils.slashesToDots(originalClassName);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldMethodName(String text, String text2, String[] strings, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New class name must not be null.");
            }

            if (this.changeLogMapping.isNewClassName(text)) {
                if (this.changeLogMapping.hasOriginalMethod(text, text2, strings, text3)) {
                    this.recordLogCounts();
                    String originalMethodName = this.changeLogMapping.getOriginalMethodName(text, text2, strings, text3);
                    this.reportNewLogErrors();
                    return originalMethodName == null ? text2 : originalMethodName;
                }
                return text2;
            }
            return text2;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getNewClassName(String text) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            String newClassName = this.changeLogMapping.getNewClassName(text);
            return newClassName == null ? text : ZKMUtils.slashesToDots(newClassName);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public boolean isOldFieldPresent(String text, String text2, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }
            return this.changeLogMapping.hasClassMapping(text) ? this.changeLogMapping.containsFieldMapping(text, text2, text3) : false;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getNewMethodName(String text, String text2, String[] strings, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            if (this.changeLogMapping.hasClassMapping(text)) {
                if (this.changeLogMapping.containsMethodMapping(text, text2, strings, text3)) {
                    this.recordLogCounts();
                    String newMethodName = this.changeLogMapping.getNewMethodName(text, text2, strings, text3);
                    this.reportNewLogErrors();
                    return newMethodName == null ? text2 : newMethodName;
                }
                return text2;
            }
            return text2;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldFieldName(String text, String text2, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New class name must not be null.");
            }
            return this.changeLogMapping.getOriginalFieldName(text, text2, text3);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getLogFileName() {
        return this.logFileName;
    }

    public boolean isOldClassPresent(String text) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }
            return this.changeLogMapping.hasClassMapping(text);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public void parseChangeLog() throws Exception {
        BufferedReader bufferedReader = null;
        ChangeLogSimpleNode input = null;
        try {
            this.changeLogMapping = new ChangeLogMapping(this.logFileName, this.scriptEnvironment);
            final ChangeLogParser instance = ChangeLogParser.instance;
            final String changeLogEncoding = ChangeLogMapping.readChangeLogEncoding(new File(this.logFileName));
            if (changeLogEncoding != null) {
                bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(this.logFileName), changeLogEncoding));
            } else {
                bufferedReader = new BufferedReader(new FileReader(this.logFileName));
            }
            if (instance == null) {
                new ChangeLogParser(bufferedReader);
            } else {
                ChangeLogParser.ReInit(bufferedReader);
            }
            input = ChangeLogParser.Input();
            input.interpret(null, 30872, 34067, 41973, this.changeLogMapping);
            ChangeLogMapping changeLogMapping;
            if (input.jjtGetNumChildren() == 0) {
                System.exit(1);
                changeLogMapping = this.changeLogMapping;
            } else {
                this.changeLogMapping.derivePackageMappingsFromClasses();
                changeLogMapping = this.changeLogMapping;
            }
            changeLogMapping.markParsingComplete();
            if (input != null) {
                input.dump();
            }
            try {
                bufferedReader.close();
            } catch (final IOException exception) {}
        } catch (final FileNotFoundException exception2) {
            throw new Exception("File Error : Couldn't open file \"" + this.logFileName + "\"");
        } catch (final ChangeLogTokenMgrError changeLogTokenMgrError) {
            throw new Exception("Lexical error while reading \"" + this.logFileName + "\" : \"" + changeLogTokenMgrError.getMessage() + "\"");
        } catch (final ChangeLogParseException exception3) {
            throw new Exception("Parse error while reading \"" + this.logFileName + "\" : \"" + exception3.getMessage() + "\"");
        } finally {
            if (input != null) {
                input.dump();
            }
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (final IOException exception4) {}
            }
        }
    }

    public List getNewClassNames() {
        try {
            return this.toDottedNames(this.changeLogMapping.getNewClassNames());
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public boolean isOldMethodPresent(String text, String text2, String[] strings, String text3) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }
            return this.changeLogMapping.hasClassMapping(text) ? this.changeLogMapping.containsMethodMapping(text, text2, strings, text3) : false;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public List getNewPackageNames() {
        try {
            return this.toDottedNames(this.changeLogMapping.getRenamedPackageNames());
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getNewMethodSignature(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            ChangeLogMethodEntry changeLogMethodEntry = this.parseMethodSignature(text2);
            return this.changeLogMapping.hasClassMapping(text)
                    ? this.getNewMethodSignature(text, changeLogMethodEntry.methodName, changeLogMethodEntry.argumentTypes, changeLogMethodEntry.returnType)
                    : text2;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public String getOldMethodName(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New class name must not be null.");
            }

            ChangeLogMethodEntry changeLogMethodEntry = this.parseMethodSignature(text2);
            return this.changeLogMapping.isNewClassName(text)
                    ? this.getOldMethodName(text, changeLogMethodEntry.methodName, changeLogMethodEntry.argumentTypes, changeLogMethodEntry.returnType)
                    : changeLogMethodEntry.methodName;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public ArrayList toDottedNames(ArrayList arrayList) throws IOException {
        for (int i = 0; i < arrayList.size(); i++) {
            String text = ZKMUtils.slashesToDots((String) arrayList.get(i));
            arrayList.set(i, text);
        }

        return arrayList;
    }

    public String getNewMethodName(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            }

            ChangeLogMethodEntry changeLogMethodEntry = this.parseMethodSignature(text2);
            return this.changeLogMapping.hasClassMapping(text)
                    ? this.getNewMethodName(text, changeLogMethodEntry.methodName, changeLogMethodEntry.argumentTypes, changeLogMethodEntry.returnType)
                    : changeLogMethodEntry.methodName;
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public boolean isOldPackagePresent(String text) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old package name must not be null.");
            }
            return this.changeLogMapping.hasPackageMapping(text);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public List getOldFieldSignaturesForClass(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Old class name must not be null.");
        }
        return this.changeLogMapping.listFieldEntries(text);
    }

    public boolean isOldMethodPresent(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("Old class name must not be null.");
            } else if (this.changeLogMapping.hasClassMapping(text)) {
                ChangeLogMethodEntry changeLogMethodEntry = this.parseMethodSignature(text2);
                return this.isOldMethodPresent(text, changeLogMethodEntry.methodName, changeLogMethodEntry.argumentTypes, changeLogMethodEntry.returnType);
            } else {
                return false;
            }
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public List getOldMethodSignatures(String text, String text2) {
        try {
            if (text == null) {
                throw new IllegalArgumentException("New class name must not be null.");
            }
            return this.changeLogMapping.findOriginalMethods(text, text2);
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }

    public List getOldPackageNames() {
        try {
            return this.toDottedNames(this.changeLogMapping.getSortedPackageNames());
        } catch (Throwable throwable) {
            throw ZKMUtils.<RuntimeException>sneakyThrow(throwable);
        }
    }
}
