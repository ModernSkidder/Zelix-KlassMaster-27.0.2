package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.config.HiddenOptionFlags;
import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.log.MessageReporter;
import com.zelix.klassmaster.util.ArrayListMultiMap;
import com.zelix.klassmaster.util.BooleanFlag;
import com.zelix.klassmaster.util.EnumerableMap;
import com.zelix.klassmaster.util.ZKMUtils;
import com.zelix.klassmaster.xml.ResourcePathTranslator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public abstract class AbstractManifestProcessor {
    public static String sectionTerminator = "&";
    public ArrayListMultiMap headers = new ArrayListMultiMap();
    public boolean endOfStream;

    public AbstractManifestProcessor(BufferedReader bufferedReader) throws ZKMException, IOException {
        boolean flag = false;
        String text = null;

        String text2;
        while ((text2 = bufferedReader.readLine()) != null) {
            if (text2.length() == 0) {
                if (flag) {
                    return;
                }
            } else if (text2.equals(sectionTerminator)) {
                if (flag) {
                    return;
                }
            } else {
                flag = true;
                if (text2.charAt(0) == ' ') {
                    this.headers.addValue(text, text2);
                } else {
                    text = this.parseHeaderLine(text2);
                }
            }
        }

        this.endOfStream = true;
    }

    public static String translateClassListValue(String text, String text2, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, BooleanFlag booleanFlag, String text3, boolean flag,
            MessageReporter messageReporter1) {
        String text4 = text + ":" + " ";
        booleanFlag.setValue(false);
        String[] strings = text2.split("\\s*[,;:\"'=\\s]\\s*");
        BooleanFlag booleanFlag1 = new BooleanFlag();
        HashMap hashMap = ZKMUtils.createHashMap();
        ArrayList arrayList = new ArrayList();

        for (String text5 : strings) {
            String text6 = text5.trim();
            int index = text6.indexOf(46);
            if (text6.length() >= 3 && index > 0 && index < text6.length() - 1 && text6.indexOf(47) == -1 && isDottedIdentifier(text6, ".")) {
                String text7 = translateClassOrPathName(text6, enumerableMap1, booleanFlag1);
                if (booleanFlag1.getValue()) {
                    hashMap.put(text6, text7);
                    arrayList.add(text6);
                } else {
                    String text8 = translateDottedClassName(text6, enumerableMap, booleanFlag1);
                    if (booleanFlag1.getValue()) {
                        hashMap.put(text6, text8);
                        arrayList.add(text6);
                    }
                }
            }
        }

        ArrayList arrayList1 = new ArrayList();
        int bd = 0;
        Iterator iterator = arrayList.iterator();

        while (iterator.hasNext()) {
            String text9 = (String) iterator.next();
            int be = text2.indexOf(text9, bd);
            String text10 = text2.substring(bd, be);
            if (text10.length() > 0) {
                arrayList1.add(text10);
            }

            arrayList1.add(text9);
            bd = be + text9.length();
        }

        if (bd < text2.length()) {
            String text11 = text2.substring(bd, text2.length());
            arrayList1.add(text11);
        }

        HashSet hashSet = ZKMUtils.createHashSet();
        HashSet hashSet1 = ZKMUtils.createHashSet();
        StringBuilder stringBuilder = new StringBuilder();
        boolean flag2 = false;
        String text12 = null;
        boolean flag3 = false;
        boolean flag4 = false;
        boolean flag5 = false;
        int count = arrayList1.size();

        for (int i = 0; i < count; i++) {
            String text13 = (String) arrayList1.get(i);
            if (hashMap.containsKey(text13)) {
                String text14 = (String) ZKMUtils.mapOrSelf(text13, hashMap);
                boolean flag6 = hashSet.add(text13);
                boolean flag7 = !hashSet1.add(text14) && flag6 && !HiddenOptionFlags.ALLOW_DUPLICATE_MANIFEST_ENTRIES;
                flag4 = flag4 || flag7;
                boolean flag8 = text14.length() == 0;
                flag3 = flag3 || flag8;
                if (!flag8 && !flag7) {
                    if (text12 != null && (text12.indexOf(59) > -1 || flag2 || stringBuilder.length() == 0)) {
                        stringBuilder.append(text12);
                        text12 = null;
                    }

                    stringBuilder.append(text14);
                    flag2 = true;
                }
            } else if (i < count - 1) {
                flag5 = true;
                text12 = text13;
            } else {
                if (text12 != null && (text12.indexOf(59) > -1 || flag2 || stringBuilder.length() == 0)) {
                    if (text12.trim().endsWith(",") && text13.trim().startsWith(",")) {
                        int bf = text12.lastIndexOf(44);
                        text12 = text12.substring(0, bf) + (bf < text12.length() - 2 ? text12.substring(bf + 1) : "");
                    }

                    stringBuilder.append(text12);
                    text12 = null;
                    flag2 = false;
                }

                stringBuilder.append(text13);
            }
        }

        String text15 = stringBuilder.toString();
        booleanFlag.setValue(text15.length() == 0 || text15.length() == 1 && text15.equals(";"));
        if (flag && flag5 && (flag3 || flag4)) {
            messageReporter1.reportWarning(
                    "WARNING:",
                    "Package names were collapsed which may have caused invalid translation of the '"
                            + text
                            + "' attribute line in manifest file in '"
                            + TempFileManager.replaceTempPaths(text3)
                            + "' : '"
                            + text2
                            + (text15.length() > 0 ? "' to '" + text15 + "'" : "'. Attribute now empty.")
            );
        }

        return text4 + text15;
    }

    public static String translateDottedClassName(String text, EnumerableMap enumerableMap, BooleanFlag booleanFlag) {
        return lookupRenamedName(text, enumerableMap, true, booleanFlag);
    }

    public static String translateClassOrPathName(String text, EnumerableMap enumerableMap, BooleanFlag booleanFlag) {
        boolean flag;
        if (text.indexOf(47) > 0) {
            if (text.indexOf(46) != -1) {
                booleanFlag.setValue(false);
                return text;
            }

            flag = true;
        } else {
            flag = false;
        }

        return lookupRenamedName(text, enumerableMap, !flag, booleanFlag);
    }

    public static boolean isDottedIdentifier(String text, String text2) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, text2);

        while (stringTokenizer.hasMoreTokens()) {
            if (!Character.isJavaIdentifierStart(stringTokenizer.nextToken().charAt(0))) {
                return false;
            }
        }

        return true;
    }

    public static String translateResourcePath(String text, EnumerableMap enumerableMap,
            ResourcePathTranslator resourcePathTranslator1) throws IOException {
        if (text.endsWith(".class")) {
            return resourcePathTranslator1.renameClassFilePath(text, enumerableMap);
        }
        return resourcePathTranslator1.hasDirectoryMapping(text)
                ? resourcePathTranslator1.renameDirectory(text)
                : resourcePathTranslator1.translateResourcePath(text);
    }

    public static String lookupRenamedName(String text, EnumerableMap enumerableMap, boolean flag,
            BooleanFlag booleanFlag) {
        String text2 = text.trim().replace('.', '/');
        String text3 = (String) enumerableMap.get(text2);
        if (text3 == null) {
            text3 = text2;
            booleanFlag.setValue(false);
        } else {
            booleanFlag.setValue(true);
        }

        return flag ? text3.replace('/', '.') : text3;
    }

    public static String translateName(String text, EnumerableMap enumerableMap) {
        return translateClassOrPathName(text, enumerableMap, new BooleanFlag());
    }

    public final String translateClassListAttribute(String text, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, BooleanFlag booleanFlag, String text2, boolean flag,
            MessageReporter messageReporter1) {
        String unwrappedHeaderValue = this.getUnwrappedHeaderValue(text);
        return this.wrapManifestLine(translateClassListValue(text, unwrappedHeaderValue, enumerableMap, enumerableMap1, booleanFlag, text2, flag, messageReporter1));
    }

    public String parseHeaderLine(String text) throws ZKMException {
        int index = text.indexOf(":");
        if (index > 0 && index != text.length() - 1) {
            String text2 = text.substring(0, index).trim();
            text2 = this.normalizeHeaderName(text2);
            if (!this.headers.containsKey(text2)) {
                String text3 = text.substring(index + 1);
                ArrayListMultiMap arrayListMultiMap;
                if (text3.length() > 0) {
                    if (text3.charAt(0) == ' ') {
                        text3 = text3.substring(1);
                        arrayListMultiMap = this.headers;
                    } else {
                        arrayListMultiMap = this.headers;
                    }
                } else {
                    arrayListMultiMap = this.headers;
                }

                arrayListMultiMap.addValue(text2, text3);
                return text2;
            } else if (text2.equals("Name")) {
                throw new ZKMException("Two 'Name' headers in the one manifest section.  Header '" + text + "' must be preceded by a blank line.");
            } else {
                throw new ZKMException("Two '" + text2 + "' headers in the one manifest section: '" + text + "'");
            }
        } else {
            throw new ZKMException("Invalid Manifest attribute '" + text + "' - " + ZKMUtils.toHexArrayLiteral(text.getBytes()));
        }
    }

    public final boolean isEndOfStream() {
        return this.endOfStream;
    }

    public final String getUnwrappedHeaderValue(String text) {
        List list1 = this.headers.getValues(text);
        if (list1 != null) {
            StringBuilder stringBuilder = new StringBuilder();

            for (int i = 0; i < list1.size(); i++) {
                String text2 = (String) list1.get(i);
                if (i > 0) {
                    text2 = text2.substring(1);
                }

                stringBuilder.append(text2);
            }

            return stringBuilder.toString();
        }
        return null;
    }

    public final boolean hasNoHeaders() {
        return this.headers.getKeyCount() == 0;
    }

    public final String getRawHeaderValue(String text) {
        List list1 = this.headers.getValues(text);
        if (list1 != null) {
            StringBuilder stringBuilder = new StringBuilder();

            for (int i = 0; i < list1.size(); i++) {
                String text2 = (String) list1.get(i);
                stringBuilder.append(text2);
                if (i < list1.size() - 1) {
                    stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
                }
            }

            return stringBuilder.toString();
        }
        return null;
    }

    public abstract void writeSection(PrintWriter printWriter, EnumerableMap enumerableMap,
            EnumerableMap enumerableMap1, Object context, String text, boolean flag,
            MessageReporter messageReporter1) throws IOException;

    public abstract String normalizeHeaderName(String text);

    public final String wrapManifestLine(String text) {
        int count = text.length();
        if (count <= 72) {
            return text;
        }

        int value = 0;
        int bc = 72;
        StringBuilder stringBuilder = new StringBuilder(text.substring(value, 72));

        while (count - bc > 71) {
            value = bc;
            bc = value + 72 - 1;
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(' ');
            stringBuilder.append(text.substring(value, bc));
        }

        if (bc < count) {
            stringBuilder.append(HiddenOptionFlags.LINE_SEPARATOR);
            stringBuilder.append(' ');
            stringBuilder.append(text.substring(bc));
        }

        return stringBuilder.toString();
    }
}
