package com.zelix.klassmaster.xml;

import com.zelix.klassmaster.util.*;

import java.io.IOException;
import java.util.*;

public class ResourcePathTranslator {
    private static String markerString;

    static {
        setMarkerString();
    }

    public Map translatedDirCache = ZKMUtils.createHashMap();
    public EnumerableMap packageRenameMap;
    public Set classRootPrefixes;
    public String[] sortedClassRootPrefixes;

    public ResourcePathTranslator(EnumerableMap enumerableMap, Set set1) {
        this.packageRenameMap = enumerableMap;
        this.classRootPrefixes = ZKMUtils.createHashSetFrom(set1);
        this.sortedClassRootPrefixes = new String[set1.size()];
        int index = 0;
        Iterator iterator = set1.iterator();

        while (iterator.hasNext()) {
            String text = (String) iterator.next();
            this.sortedClassRootPrefixes[index++] = text;
        }

        Arrays.sort(this.sortedClassRootPrefixes, CaseInsensitiveComparator.getInstance());
    }

    public static String getMarkerString() {
        return markerString;
    }

    public static String renamePackagePath(String text, EnumerableMap enumerableMap) {
        return renamePackagePath(text, enumerableMap, new MutableInt());
    }

    public static String renamePackagePath(String text, EnumerableMap enumerableMap, MutableInt mutableInt) {
        String text2 = text;
        mutableInt.setValue(0);
        if (enumerableMap == null) {
            return text2;
        }

        text2 = text2.trim();
        StringBuilder stringBuilder = new StringBuilder(text2);
        StringBuilder stringBuilder1 = new StringBuilder();

        while (true) {
            String text3 = stringBuilder.toString();
            String text4 = (String) enumerableMap.get(text3);
            if (text4 != null) {
                if (!text4.equals(text3)) {
                    stringBuilder1.setLength(0);
                    stringBuilder1.append(text4);
                    String text5 = text2.substring(text3.length());
                    if (stringBuilder1.length() == 0 && text5.length() > 0 && text5.charAt(0) == '/') {
                        text5 = text5.substring(1);
                    }

                    stringBuilder1.append(text5);
                    mutableInt.setValue(ZKMStringUtils.countChar(text3, '/') + 1);
                    return stringBuilder1.toString();
                }
                break;
            }

            int length2 = text3.lastIndexOf("/");
            if (length2 <= -1) {
                break;
            }

            stringBuilder.setLength(length2);
        }

        return text2;
    }

    public static String renameResourceParentPath(String text, EnumerableMap enumerableMap) {
        String text2 = text;
        if (enumerableMap == null) {
            return text2;
        }

        text2 = text2.trim();
        int index = text2.lastIndexOf(47);
        if (index <= 0) {
            return text2;
        }

        String text3 = text2.substring(index);
        String text4 = text2.substring(0, index);
        String text5;
        if (text4.length() > 0 && text4.charAt(0) == '/') {
            text5 = "/";
            text4 = text4.substring(1);
        } else {
            text5 = "";
        }

        StringBuilder stringBuilder = new StringBuilder(text4);
        StringBuilder stringBuilder1 = new StringBuilder();

        while (true) {
            String text6 = stringBuilder.toString();
            String text7 = (String) enumerableMap.get(text6);
            if (text7 != null) {
                if (!text7.equals(text6)) {
                    stringBuilder1.setLength(0);
                    stringBuilder1.append(text7);
                    String text8 = text4.substring(text6.length());
                    if (stringBuilder1.length() == 0 && text8.length() > 0 && text8.charAt(0) == '/') {
                        text8 = text8.substring(1);
                    }

                    stringBuilder1.append(text8);
                    if (stringBuilder1.length() == 0) {
                        text3 = text3.substring(1);
                    }

                    return text5 + stringBuilder1.toString() + text3;
                }
                break;
            }

            int length2 = text6.lastIndexOf("/");
            if (length2 <= -1) {
                break;
            }

            stringBuilder.setLength(length2);
        }

        return text2;
    }

    public static void setMarkerString() {
        markerString = "gb0eob";
    }

    public static String translateRelativePath(String text, String text2, boolean flag, EnumerableMap enumerableMap) {
        String text3 = text2;
        String text4 = text;
        boolean flag2 = false;
        if (text3.length() == 0) {
            return text3;
        }

        if (flag && text3.charAt(0) == '/') {
            flag2 = true;
            if (text3.length() == 1) {
                return text3;
            }

            text3 = text3.substring(1);
        }

        if (text4.indexOf(92) > -1) {
            text4 = text4.replace('\\', '/');
        }

        StringTokenizer stringTokenizer = new StringTokenizer(text4, "/");
        ArrayList arrayList = new ArrayList(stringTokenizer.countTokens());

        while (stringTokenizer.hasMoreTokens()) {
            arrayList.add(stringTokenizer.nextToken());
        }

        String text5 = "";
        StringBuilder stringBuilder = new StringBuilder();
        int count = arrayList.size();

        for (int i = count - 1; i >= 0; i += -1) {
            if (stringBuilder.length() > 0) {
                stringBuilder.insert(0, '/');
            }

            String text6 = (String) arrayList.get(i);
            String text7 = text6;
            stringBuilder.insert(0, text7);
            if (enumerableMap.containsKey(stringBuilder.toString())) {
                text5 = stringBuilder.toString();
            } else if (text5.length() > 0) {
                break;
            }
        }

        String text8 = null;
        String text9 = null;
        StringBuilder stringBuilder1 = new StringBuilder();
        StringTokenizer stringTokenizer1 = new StringTokenizer(text3, "/");
        count = stringTokenizer1.countTokens();

        for (int i = 0; i < count; i++) {
            stringBuilder.setLength(0);
            stringBuilder.append(text5);
            if (stringBuilder.length() > 0) {
                stringBuilder.append('/');
            }

            if (stringBuilder1.length() > 0) {
                stringBuilder1.append('/');
            }

            String text10 = stringTokenizer1.nextToken();
            stringBuilder1.append(text10);
            stringBuilder.append(stringBuilder1.toString());
            if (!enumerableMap.containsKey(stringBuilder.toString())) {
                break;
            }

            text8 = stringBuilder.toString();
            text9 = stringBuilder1.toString();
        }

        if (text8 != null) {
            String text11 = (String) enumerableMap.get(text8);
            if (text5.length() > 0) {
                String text12 = (String) enumerableMap.get(text5);
                if (text8.length() > text5.length()) {
                    String text13 = "";
                    if (text11.length() != text12.length()) {
                        if (text11.length() > text12.length()) {
                            text13 = text11.substring(text12.length() + (text11.indexOf(47) == -1 ? 0 : 1));
                        } else {
                            text13 = "..";
                        }
                    }

                    if (text9 != null && text9.length() < text3.length()) {
                        String text14 = text3.substring(text9.length() + (text13.length() > 0 ? 0 : 1));
                        String text15 = text13 + text14;
                        return flag2 ? '/' + text15 : text15;
                    }
                    return flag2 ? '/' + text13 : text13;
                }
                return flag2 ? '/' + text3 : text3;
            } else if (text9 != null && text9.length() < text3.length()) {
                String text16 = text3.substring(text9.length() + (text11.length() > 0 ? 0 : 1));
                String text17 = text11 + text16;
                return flag2 ? '/' + text17 : text17;
            } else {
                return flag2 ? '/' + text11 : text11;
            }
        } else {
            return flag2 ? '/' + text3 : text3;
        }
    }

    public static String translateRelativeReference(String text, String text2, EnumerableMap enumerableMap) {
        String text3 = text;
        String text4 = text2;
        text3 = text3.trim();
        text4 = text4.trim();
        if (text3.length() > 0 && text3.charAt(0) == '/') {
            text3 = text3.substring(1);
        }

        int index = text3.lastIndexOf(47);
        if (index <= 0) {
            return text4;
        }

        String text5 = null;
        StringBuilder stringBuilder = new StringBuilder(text3.substring(0, index));

        String text6;
        while (true) {
            String text7 = stringBuilder.toString();
            text6 = (String) enumerableMap.get(text7);
            if (text6 != null) {
                text5 = text7;
                break;
            }

            int length2 = text7.lastIndexOf("/");
            if (length2 <= -1) {
                break;
            }

            stringBuilder.setLength(length2);
        }

        if (text5 != null && !text5.equals(text6)) {
            String text8 = text3.substring(text5.length() + 1);
            if (text8.length() >= text4.length()) {
                return text4;
            }

            String text9;
            if (!text4.equals(text3)) {
                String text10 = text3.substring(0, text3.indexOf(text4) - 1);
                text9 = (String) enumerableMap.get(text10);
            } else {
                text9 = "";
            }

            String text11;
            if (text9.equals(text6)) {
                text11 = text8;
            } else if (text6.startsWith(text9)) {
                StringBuilder stringBuilder1 = new StringBuilder();
                int bc = text9.length();
                StringBuilder stringBuilder2;
                char bd;
                if (bc == 0) {
                    stringBuilder1.append(text6);
                    stringBuilder2 = stringBuilder1;
                    bd = '/';
                } else {
                    stringBuilder1.append(text6.substring(bc + 1));
                    stringBuilder2 = stringBuilder1;
                    bd = '/';
                }

                stringBuilder2.append(bd);
                stringBuilder1.append(text8);
                text11 = stringBuilder1.toString();
            } else {
                text11 = "../" + text8;
            }

            return text11;
        }
        return text4;
    }

    public String renameDirectory(String text) {
        String text2 = text;
        String text3 = "";
        String text4 = "";
        if (text2.charAt(0) == '/') {
            text2 = text2.substring(1);
            text3 = "/";
        }

        EnumerableMap enumerableMap;
        if (text2.charAt(text2.length() - 1) == '/') {
            text2 = text2.substring(0, text2.length() - 1);
            text4 = "/";
            enumerableMap = this.packageRenameMap;
        } else {
            enumerableMap = this.packageRenameMap;
        }

        String text5 = (String) enumerableMap.get(text2);
        return text5 != null ? text3 + text5 + (text5.length() > 0 ? text4 : "") : text;
    }

    public boolean hasDirectoryMapping(String text) {
        String text2 = text;
        if (text2.charAt(0) == '/') {
            text2 = text2.substring(1);
        }

        EnumerableMap enumerableMap;
        if (text2.charAt(text2.length() - 1) == '/') {
            text2 = text2.substring(0, text2.length() - 1);
            enumerableMap = this.packageRenameMap;
        } else {
            enumerableMap = this.packageRenameMap;
        }

        return enumerableMap.containsKey(text2);
    }

    public String translateResourcePath(String text) throws IOException {
        if (text.indexOf("//") == -1
                && text.indexOf("\\") == -1
                && text.indexOf(":") == -1
                && text.indexOf("!") == -1
                && text.indexOf(" ") == -1
                && text.indexOf("'") == -1
                && text.indexOf("[") == -1
                && text.indexOf("(") == -1) {
            String text2 = text;
            String text3 = "";
            String text4;
            byte bd;
            if (text2.charAt(0) == '/') {
                text2 = text2.substring(1);
                text3 = "/";
                text4 = text2;
                bd = 47;
            } else {
                text4 = text2;
                bd = 47;
            }

            int index = text4.lastIndexOf(bd);
            if (index >= 0) {
                String text5 = text2.substring(index + 1);
                String text6 = text2.substring(0, index);
                String text7 = (String) this.translatedDirCache.get(text6);
                if (text7 != null) {
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append(text3);
                    stringBuilder.append(text7);
                    if (text7.length() > 0
                            && text7.charAt(text7.length() - 1) != '/'
                            && (text5.length() > 0 && text5.charAt(0) != '/' || text5.length() == 0 && text.endsWith("/"))) {
                        stringBuilder.append("/");
                    }

                    stringBuilder.append(text5);
                    return stringBuilder.toString();
                }

                String text8 = "";

                for (int i = this.sortedClassRootPrefixes.length - 1; i >= 0; i += -1) {
                    if (text6.startsWith(this.sortedClassRootPrefixes[i])) {
                        text8 = this.sortedClassRootPrefixes[i];
                        text6 = text6.substring(this.sortedClassRootPrefixes[i].length());
                        break;
                    }
                }

                StringBuilder stringBuilder1 = new StringBuilder(text6);

                while (true) {
                    String text9 = stringBuilder1.toString();
                    String text10 = (String) this.packageRenameMap.get(text9);
                    if (text10 != null) {
                        StringBuilder stringBuilder2 = new StringBuilder(text10);
                        String text11 = text6.substring(text9.length());
                        if (stringBuilder2.length() == 0 && text11.length() > 0 && text11.charAt(0) == '/') {
                            text11 = text11.substring(1);
                        }

                        stringBuilder2.append(text11);
                        this.translatedDirCache.put(text8 + text6, text8 + stringBuilder2.toString());
                        if (stringBuilder2.length() > 0) {
                            stringBuilder2.append("/");
                        }

                        stringBuilder2.append(text5);
                        return text3 + text8 + stringBuilder2.toString();
                    }

                    int bc = text9.lastIndexOf("/");
                    if (bc <= -1) {
                        this.translatedDirCache.put(text8 + text6, text8 + text6);
                        break;
                    }

                    stringBuilder1.setLength(bc);
                }
            }

            return text;
        } else {
            return text;
        }
    }

    public String translateRelativePath(String text, String text2, boolean flag) {
        return translateRelativePath(text, text2, flag, this.packageRenameMap);
    }

    public String renamePackagePath(String text) {
        return renamePackagePath(text, this.packageRenameMap);
    }

    public String renameClassFilePath(String text, EnumerableMap enumerableMap) {
        if (enumerableMap != null) {
            int value = text.indexOf(".class");
            String text2 = text.substring(0, value);
            String text3 = "";
            Object context;
            if (text2.charAt(0) == '/') {
                text2 = text2.substring(1);
                text3 = "/";
                context = enumerableMap.get(text2);
            } else {
                context = enumerableMap.get(text2);
            }

            String text4 = (String) context;
            if (text4 != null) {
                return text3 + text4 + ".class";
            }

            String text5 = "";

            for (int i = this.sortedClassRootPrefixes.length - 1; i >= 0; i += -1) {
                if (text2.startsWith(this.sortedClassRootPrefixes[i])) {
                    text5 = this.sortedClassRootPrefixes[i];
                    break;
                }
            }

            if (text5.length() > 0) {
                return text3 + text5 + (String) ZKMUtils.mapOrSelf(text2.substring(text5.length()), enumerableMap) + ".class";
            }
        }

        return text;
    }
}
