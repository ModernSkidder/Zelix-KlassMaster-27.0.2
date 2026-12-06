package com.zelix.klassmaster.script;

import com.zelix.klassmaster.archive.ZKMFileUtils;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.exceptions.ZKMProcessingException;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.*;
import java.util.ArrayList;
import java.util.Properties;

public class ScriptPreprocessor {
    public static final String USER_DIR = System.getProperty("user.dir");
    public final String delimiter = "%";
    public final String directiveStart = '<' + this.delimiter;
    public final String directiveEnd = this.delimiter + '>';
    public File includeDirectory;
    public Properties properties;
    public String processedText;

    public ScriptPreprocessor(String text, String text2, Properties properties1, String text3) throws ZKMException {
        this(text, null, properties1, null, null);
    }

    public ScriptPreprocessor(String text, String text2, Properties properties1, String text3,
            String text4) throws ZKMException {
        this.properties = properties1;
        if (!ZKMUtils.getHashedProperty(
                        "b90e12da2adf99f479ecad90a530ea33b8701422fbbe250b5d5f8edb8f7096c8b61dba24a593c4406c81f08cf9f129d95040be9487d1c7f1b0a53713dd37cb2d",
                        "true",
                        properties1
                )
                .equals("false")) {
            HiddenOptionFlags.skipFrameCompatibilityCheck = true;
        } else {
            HiddenOptionFlags.skipFrameCompatibilityCheck = false;
        }

        ArrayList arrayList = new ArrayList();
        this.processedText = this.preprocessFile(text, arrayList);
    }

    public ScriptPreprocessor(String text, Properties properties1) throws ZKMException {
        this(text, null, properties1, null);
    }

    public boolean isBlank(String text) {
        int count = text.length();

        for (int i = 0; i < count; i++) {
            if (text.charAt(i) != ' ') {
                return false;
            }
        }

        return true;
    }

    public BufferedReader createReader() {
        return new BufferedReader(new StringReader(this.processedText));
    }

    public String describeIncludeChain(ArrayList arrayList) {
        StringBuffer stringBuffer = new StringBuffer();

        for (int i = arrayList.size() - 1; i >= 0; i += -1) {
            String text = (String) arrayList.get(i);
            if (i == arrayList.size() - 1) {
                stringBuffer.append("'" + text + "'");
            } else {
                stringBuffer.append(" included in '" + text + "'");
            }
        }

        return stringBuffer.toString();
    }

    public String processIncludeDirective(String text, ArrayList arrayList) throws ZKMException {
        int value = text.indexOf("include");
        if (value == -1) {
            throw new ZKMProcessingException(
                    "PREPROCESSOR ERROR: Missing 'include' within '"
                            + this.directiveStart
                            + text
                            + this.directiveEnd
                            + "' in file "
                            + this.describeIncludeChain(arrayList)
            );
        }

        if (!this.isBlank(text.substring(0, value))) {
            throw new ZKMProcessingException(
                    "PREPROCESSOR ERROR: Invalid 'include' directive '"
                            + this.directiveStart
                            + text
                            + this.directiveEnd
                            + "'. String '"
                            + text.substring(0, value)
                            + "' is extraneous in file "
                            + this.describeIncludeChain(arrayList)
            );
        }

        int index = text.indexOf("\"", value + "include".length());
        if (index > -1) {
            if (this.isBlank(text.substring(value + "include".length(), index))) {
                int bc = text.indexOf("\"", index + "\"".length());
                if (bc > -1) {
                    String text2 = text.substring(index + "\"".length(), bc);
                    if (!this.isBlank(text.substring(bc + "\"".length()))) {
                        throw new ZKMProcessingException(
                                "PREPROCESSOR ERROR: Invalid 'include' directive '"
                                        + this.directiveStart
                                        + text
                                        + this.directiveEnd
                                        + "'. String '"
                                        + text.substring(bc + "\"".length())
                                        + "' is extraneous in file "
                                        + this.describeIncludeChain(arrayList)
                        );
                    }

                    String absolutePath;
                    if (ZKMFileUtils.isRelativePath(text2)) {
                        if (this.includeDirectory != null) {
                            File file1 = new File(this.includeDirectory, text2);
                            if (!file1.exists()) {
                                File file2 = new File(USER_DIR, text2);
                                if (!file2.exists()) {
                                    throw new ZKMProcessingException(
                                            "PREPROCESSOR ERROR: Could not find either '"
                                                    + file1.getAbsolutePath()
                                                    + "' or '"
                                                    + file2.getAbsolutePath()
                                                    + "' as specified in '"
                                                    + "include"
                                                    + "' directive '"
                                                    + this.directiveStart
                                                    + text
                                                    + this.directiveEnd
                                                    + "' in file "
                                                    + this.describeIncludeChain(arrayList)
                                    );
                                }

                                absolutePath = file2.getAbsolutePath();
                            } else {
                                absolutePath = file1.getAbsolutePath();
                            }
                        } else {
                            File file3 = new File(USER_DIR, text2);
                            absolutePath = file3.getAbsolutePath();
                        }
                    } else {
                        absolutePath = text2;
                    }

                    return this.preprocessFile(absolutePath, ZKMUtils.copyArrayList(arrayList));
                }
                throw new ZKMProcessingException(
                        "PREPROCESSOR ERROR: Missing closing '\"' in 'include' directive '"
                                + this.directiveStart
                                + text
                                + this.directiveEnd
                                + "' in file "
                                + this.describeIncludeChain(arrayList)
                );
            }
            throw new ZKMProcessingException(
                    "PREPROCESSOR ERROR: Invalid 'include' directive '"
                            + this.directiveStart
                            + text
                            + this.directiveEnd
                            + "'. String '"
                            + text.substring(value + "include".length(), index)
                            + "' is extraneous in file "
                            + this.describeIncludeChain(arrayList)
            );
        }
        throw new ZKMProcessingException(
                "PREPROCESSOR ERROR: Missing opening '\"' in 'include' directive '"
                        + this.directiveStart
                        + text
                        + this.directiveEnd
                        + "' in file "
                        + this.describeIncludeChain(arrayList)
        );
    }

    public String substituteProperties(String text) {
        StringBuffer stringBuffer = new StringBuffer((int) (text.length() * 1.2));
        int value = 0;

        int index;
        while ((index = text.indexOf(this.delimiter, value)) > -1) {
            stringBuffer.append(text.substring(value, index));
            StringBuffer stringBuffer1;
            String text2;
            if (index != 0 && text.charAt(index - 1) == '<') {
                stringBuffer1 = stringBuffer;
                text2 = this.delimiter;
            } else if (index < text.length() - 3) {
                if (text.charAt(index + 1) != '>') {
                    int bc = text.indexOf(this.delimiter, index + this.delimiter.length());
                    if (bc > -1) {
                        label54:
                        if (bc > index + this.delimiter.length()) {
                            String text3;
                            int bd;
                            String text4;
                            if (index > this.delimiter.length()) {
                                if (text.charAt(index - this.delimiter.length()) == '<') {
                                    if (text.length() - bc >= this.delimiter.length()) {
                                        if (text.charAt(bc + this.delimiter.length()) == '>') {
                                            stringBuffer1 = stringBuffer;
                                            text2 = this.delimiter;
                                            break label54;
                                        }

                                        text3 = text;
                                        bd = index;
                                        text4 = this.delimiter;
                                    } else {
                                        text3 = text;
                                        bd = index;
                                        text4 = this.delimiter;
                                    }
                                } else {
                                    text3 = text;
                                    bd = index;
                                    text4 = this.delimiter;
                                }
                            } else {
                                text3 = text;
                                bd = index;
                                text4 = this.delimiter;
                            }

                            String text5 = text3.substring(bd + text4.length(), bc);
                            String property = null;
                            if (this.properties != null) {
                                property = this.properties.getProperty(text5);
                            }

                            if (property == null) {
                                property = System.getProperty(text5);
                            }

                            if (property != null) {
                                stringBuffer.append(property);
                                value = bc + this.delimiter.length();
                            } else {
                                stringBuffer.append(this.delimiter);
                                value = index + this.delimiter.length();
                            }
                            continue;
                        }
                        stringBuffer1 = stringBuffer;
                        text2 = this.delimiter;
                    } else {
                        stringBuffer1 = stringBuffer;
                        text2 = this.delimiter;
                    }

                    stringBuffer1.append(text2);
                    value = index + this.delimiter.length();
                    continue;
                }

                stringBuffer1 = stringBuffer;
                text2 = this.delimiter;
            } else {
                stringBuffer1 = stringBuffer;
                text2 = this.delimiter;
            }

            stringBuffer1.append(text2);
            value = index + this.delimiter.length();
        }

        stringBuffer.append(text.substring(value));
        return stringBuffer.toString();
    }

    public String preprocessFile(String text, ArrayList arrayList) throws ZKMException {
        arrayList.add(text);
        StringBuffer stringBuffer = new StringBuffer(1028);
        BufferedReader bufferedReader = null;

        try {
            bufferedReader = ZKMFileUtils.openReaderForPath(text, HiddenOptionFlags.SCRIPT_ENCODING);
            StringBuffer stringBuffer1 = new StringBuffer();
            int be = bufferedReader.read();

            while (true) {
                int value = be;
                if (be == -1) {
                    String text2 = stringBuffer1.toString();
                    text2 = this.substituteProperties(text2);
                    int value2 = 0;
                    String text3 = text2;

                    int bc;
                    for (String text4 = this.directiveStart; (bc = text3.indexOf(text4, value2)) > -1; text4 = this.directiveStart) {
                        stringBuffer.append(text2.substring(value2, bc));
                        int bd = text2.indexOf(this.directiveEnd, bc);
                        if (bd <= -1) {
                            throw new ZKMProcessingException(
                                    "PREPROCESSOR ERROR: '"
                                            + this.directiveStart
                                            + "' without a matching '"
                                            + this.directiveEnd
                                            + "' in file "
                                            + this.describeIncludeChain(arrayList)
                            );
                        }

                        String text5 = this.processIncludeDirective(text2.substring(bc + this.directiveStart.length(), bd), arrayList);
                        stringBuffer.append(text5);
                        value2 = bd + this.directiveEnd.length();
                        text3 = text2;
                    }

                    stringBuffer.append(text2.substring(value2));
                    return stringBuffer.toString();
                }

                stringBuffer1.append((char) value);
                be = bufferedReader.read();
            }
        } catch (FileNotFoundException fileNotFoundException) {
            throw new ZKMProcessingException("PREPROCESSOR ERROR: Couldn't find file " + this.describeIncludeChain(arrayList));
        } catch (IOException iOException1) {
            throw new ZKMProcessingException("PREPROCESSOR ERROR: " + iOException1.toString() + " in " + this.describeIncludeChain(arrayList));
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException iOException) {}
            }
        }
    }

    public String getProcessedText() {
        return this.processedText;
    }
}
