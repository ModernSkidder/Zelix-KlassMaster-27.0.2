package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.classfile.ProgramClass;
import com.zelix.klassmaster.classfile.hierarchy.ClassHierarchyNode;
import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.*;
import com.zelix.klassmaster.xml.ResourcePathTranslator;

import java.io.*;
import java.util.*;
import java.util.Map.Entry;

public class JadFile {
    public static String sectionTerminator;
    private static int[] flowControlTable;

    static {
        g(new int[4]);
        sectionTerminator = "&";
    }

    public OrderedIndexedMap attributes = new OrderedIndexedMap();
    public String jadFilePath;
    public String jadFileName;
    public String expectedFinalSha256;

    public JadFile(InputFileLocation inputFileLocation) throws ZKMException {
        if (inputFileLocation == null) {
            throw new IllegalArgumentException("Null JAD file");
        }

        this.jadFilePath = inputFileLocation.getQualifiedName();
        this.jadFileName = inputFileLocation.getFile().getName();
        if (inputFileLocation.getExpectedFinalSha256() != null) {
            this.expectedFinalSha256 = inputFileLocation.getExpectedFinalSha256().toLowerCase();
        }

        BufferedReader bufferedReader = null;

        try {
            String text = HiddenOptionFlags.JAD_ENCODING;
            String text2;
            if (text == null) {
                text = "UTF-8";
                text2 = this.jadFilePath;
            } else {
                text2 = this.jadFilePath;
            }

            bufferedReader = ZKMFileUtils.openReaderForPath(text2, text);

            String text3;
            while ((text3 = bufferedReader.readLine()) != null) {
                if (!text3.equals("") && !text3.equals(sectionTerminator)) {
                    this.parseAttributeLine(text3);
                }
            }

            this.requireAttribute("MIDlet-Name");
            this.requireAttribute("MIDlet-Jar-URL");
            this.requireAttribute("MIDlet-Jar-Size");
        } catch (IOException iOException1) {
            throw new ZKMException("IOException while reading JAD : '" + this.jadFilePath + "' : " + iOException1);
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException iOException) {
                    throw new ZKMException("IOException while closing JAD : '" + this.jadFilePath + "' : " + iOException);
                }
            }
        }
    }

    public static void g(int[] values) {
        flowControlTable = values;
    }

    public static int[] getFlowControlTable() {
        return flowControlTable;
    }

    public void requireAttribute(String text) throws ZKMException {
        if (!this.attributes.containsKey(text)) {
            throw new ZKMException("JAD file '" + this.jadFilePath + "' does not contain a " + text + " attribute.");
        }
    }

    public String parseAttributeLine(String text) throws ZKMException {
        int index = text.indexOf(":");
        if (index > 0 && index != text.length() - 1) {
            String text2 = text.substring(0, index).trim();
            OrderedIndexedMap orderedIndexedMap;
            if (text2.equalsIgnoreCase("MIDlet-Name")) {
                text2 = "MIDlet-Name";
                orderedIndexedMap = this.attributes;
            } else if (text2.equalsIgnoreCase("MIDlet-Jar-URL")) {
                text2 = "MIDlet-Jar-URL";
                orderedIndexedMap = this.attributes;
            } else if (text2.equalsIgnoreCase("MIDlet-Jar-Size")) {
                text2 = "MIDlet-Jar-Size";
                orderedIndexedMap = this.attributes;
            } else {
                orderedIndexedMap = this.attributes;
            }

            if (orderedIndexedMap.containsKey(text2)) {
                throw new ZKMException("Two '" + text2 + "' headers in the JAD: '" + text + "'");
            }

            String text3 = text.substring(index + 1).trim();
            this.attributes.put(text2, text3);
            return text2;
        }
        throw new ZKMException("Invalid JAD attribute '" + text + "'");
    }

    public String getJadFilePath() {
        return this.jadFilePath;
    }

    public String getAttribute(Object context) {
        return (String) this.attributes.get(context);
    }

    public void writeTranslatedJad(File file1, EnumerableMap enumerableMap, EnumerableMap enumerableMap1, String text,
            MessageReporter messageReporter1) throws ZKMException {
        if (file1 == null) {
            throw new IllegalArgumentException("Null output JAD file");
        }

        boolean flag = false;
        HashSet hashSet = ZKMUtils.createHashSet(ZKMUtils.getPrimeCapacity(enumerableMap.size()));
        Iterator iterator = enumerableMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry entry = (Entry) iterator.next();
            if (!hashSet.add(entry.getValue())) {
                flag = true;
                break;
            }
        }

        PrintWriter printWriter = null;
        boolean flag2 = false;

        try {
            flag2 = true;
            String text2 = HiddenOptionFlags.JAD_ENCODING;
            if (text2 == null) {
                text2 = "UTF-8";
            }

            printWriter = new PrintWriter(new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file1), text2)));
            Enumeration enumeration = this.attributes.keyEnumeration();

            while (enumeration.hasMoreElements()) {
                String text3 = (String) enumeration.nextElement();
                String attribute = this.getAttribute(text3);
                if (text3.equals("MIDlet-Icon")) {
                    printWriter.println(text3 + ":" + " " + ResourcePathTranslator.renameResourceParentPath(attribute, enumerableMap));
                } else if (text3.startsWith("MIDlet-") && NumericStringUtil.isInteger(text3.substring("MIDlet-".length()))) {
                    printWriter.println(ManifestHandler.translateMidletValue(text3, attribute, enumerableMap, enumerableMap1));
                } else {
                    BooleanFlag booleanFlag = new BooleanFlag(false);
                    String message = AbstractManifestProcessor.translateClassListValue(
                            text3, attribute, enumerableMap, enumerableMap1, booleanFlag, text, flag, messageReporter1
                    );
                    if (!booleanFlag.getValue() || HiddenOptionFlags.KEEP_UNCHANGED_MANIFEST_ENTRIES) {
                        printWriter.println(message);
                    }
                }
            }

            printWriter.println();
            flag2 = false;
        } catch (IOException iOException) {
            throw new ZKMException("IOException while writing JAD : '" + file1.getAbsolutePath() + "' : " + iOException);
        } finally {
            if (flag2) {
                if (printWriter != null) {
                    printWriter.close();
                }
            }
        }

        printWriter.close();
    }

    public long getJarSize() throws JadFileException {
        String number = (String) this.attributes.get("MIDlet-Jar-Size");
        if (number != null) {
            try {
                return Long.parseLong(number);
            } catch (NumberFormatException numberFormatException) {
                throw new JadFileException(
                        "JAD file '" + this.jadFilePath + "' has an invalid " + "MIDlet-Jar-Size" + " value of '" + number + "' : " + numberFormatException.toString()
                );
            }
        } else {
            throw new JadFileException("JAD file '" + this.jadFilePath + "' has no " + "MIDlet-Jar-Size" + " attribute");
        }
    }

    public void setJarSize(long value) {
        String text = (String) this.attributes.put("MIDlet-Jar-Size", String.valueOf(value));
    }

    public String getJarFileName() throws ZKMException {
        String text = (String) this.attributes.get("MIDlet-Jar-URL");
        if (text != null) {
            int index = text.lastIndexOf("/");
            String text2;
            if (index > -1) {
                if (index >= text.length()) {
                    throw new ZKMException("JAD file '" + this.jadFilePath + "' has an invalid " + "MIDlet-Jar-URL" + " value of '" + text + "'");
                }

                text2 = text.substring(index + 1);
            } else {
                text2 = text;
            }

            int index2 = text2.indexOf("?");
            if (index2 > -1) {
                text2 = text2.substring(0, index2);
            }

            return text2;
        }
        throw new ZKMException("JAD file '" + this.jadFilePath + "' has no " + "MIDlet-Jar-URL" + " attribute");
    }

    public void collectMidletClasses(String text, Map map1) {
        String text2 = " in '" + text + "'";
        Enumeration enumeration = this.attributes.keyEnumeration();

        while (enumeration.hasMoreElements()) {
            String text3 = (String) enumeration.nextElement();
            if (text3.startsWith("MIDlet-") && NumericStringUtil.isInteger(text3.substring("MIDlet-".length()))) {
                String attribute = this.getAttribute(text3);
                StringTokenizer stringTokenizer1 = new StringTokenizer(attribute, ",", true);
                int index = 0;

                while (stringTokenizer1.hasMoreTokens()) {
                    String text4 = stringTokenizer1.nextToken().trim();
                    if (text4.equals(",")) {
                        index++;
                    } else {
                        switch (index) {
                            case 0:
                            case 1:
                                break;
                            case 2:
                                String text5 = ZKMUtils.dotsToSlashes(text4);
                                ProgramClass programClass2 = ClassHierarchyNode.findProgramClass(text5);
                                if (programClass2 != null) {
                                    map1.put(programClass2, text3 + text2);
                                }
                                break;
                            default:
                                String[] strings = new String[]{"'" + text3 + "' has invalid value '" + attribute + "' : " + index};
                                ZKMAssert.assertTrue(false, strings);
                        }
                    }
                }
            } else if (!text3.equals("MIDlet-Icon")) {
                String attribute2 = this.getAttribute(text3);
                StringTokenizer stringTokenizer = new StringTokenizer(attribute2, " ,", true);

                while (stringTokenizer.hasMoreTokens()) {
                    String text6 = stringTokenizer.nextToken();
                    if (text6.length() >= 3 && text6.indexOf(".") > -1 && text6.indexOf("/") == -1) {
                        int index2 = text6.indexOf(".");
                        if (index2 > 0 && index2 < text6.length() - 1) {
                            String text7 = ".";
                            if (AbstractManifestProcessor.isDottedIdentifier(text6, text7)) {
                                String text8 = ZKMUtils.dotsToSlashes(text6);
                                ProgramClass programClass1 = ClassHierarchyNode.findProgramClass(text8);
                                if (programClass1 != null) {
                                    map1.put(programClass1, text3 + text2);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public String getJadFileName() {
        return this.jadFileName;
    }
}
