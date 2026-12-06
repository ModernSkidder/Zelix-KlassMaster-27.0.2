package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.exceptions.ZKMException;
import com.zelix.klassmaster.util.SetMultiMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.Map.Entry;

public class JarIndexSection {
    public static String sectionTerminator;

    static {
        try {
            staticInit();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public boolean firstSection;
    public ArrayList entries = new ArrayList();
    public String jarName;
    public boolean endOfStream;

    public JarIndexSection(BufferedReader bufferedReader) throws IOException {
        boolean flag = false;

        String text;
        while ((text = bufferedReader.readLine()) != null) {
            if (text.equals("")) {
                if (flag) {
                    return;
                }
            } else if (text.equals(sectionTerminator)) {
                if (flag) {
                    return;
                }
            } else if (!flag) {
                flag = true;
                this.jarName = text;
            } else if (text.charAt(0) == ' ') {
                String text2 = (String) this.entries.get(this.entries.size() - 1);
                String text3 = text2 + text.substring(1, text.length() - 1);
                this.entries.add(text3);
            } else {
                this.entries.add(text);
            }
        }

        this.endOfStream = true;
    }

    private static void staticInit() {
        sectionTerminator = "&";
    }

    public boolean hasNoEntries() {
        return this.entries.size() == 0;
    }

    public Set resolveEntries(String text, SourceArchive sourceArchive1, Map map1, SetMultiMap setMultiMap,
            SetMultiMap setMultiMap1) throws ZKMException {
        HashMap hashMap = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(map1.size()));
        String qualifiedPath = sourceArchive1.getQualifiedPath();
        if (this.firstSection) {
            hashMap.put(qualifiedPath, sourceArchive1);
        } else {
            Iterator iterator = map1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                String text2 = (String) entry.getKey();
                if (!text2.equals(qualifiedPath) && text2.endsWith(text.replace("\\", "/"))) {
                    hashMap.put(text2, entry.getValue());
                }
            }
        }

        if (hashMap.size() == 0) {
            return null;
        }

        SourceArchive sourceArchive3;
        if (hashMap.size() > 1) {
            HashMap hashMap1 = ZKMUtils.createHashMap(ZKMUtils.getPrimeCapacity(hashMap.size()));
            Iterator iterator2 = hashMap.entrySet().iterator();

            label70:
            while (iterator2.hasNext()) {
                Entry entry1 = (Entry) iterator2.next();
                String text3 = (String) entry1.getKey();
                SourceArchive sourceArchive2 = (SourceArchive) entry1.getValue();
                Iterator iterator1 = this.entries.iterator();

                while (iterator1.hasNext()) {
                    String text4 = (String) iterator1.next();
                    if (text4.indexOf("/") == -1 && !text4.endsWith(".class") && !setMultiMap.getValues(sourceArchive2).contains(text4)) {
                        continue label70;
                    }
                }

                hashMap1.put(text3, sourceArchive2);
            }

            if (hashMap1.size() == 0) {
                return null;
            }

            if (hashMap1.size() > 1) {
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("ERROR:");
                stringBuilder.append(" More than one matching JAR file for name '");
                stringBuilder.append(text);
                stringBuilder.append("' : '");
                int index = 0;
                Set set3 = hashMap1.keySet();
                int count = set3.size();
                Iterator iterator3 = set3.iterator();

                while (iterator3.hasNext()) {
                    String text5 = (String) iterator3.next();
                    stringBuilder.append(text5);
                    stringBuilder.append("'");
                    if (++index < count) {
                        stringBuilder.append(", ");
                    }
                }

                throw new ZKMException(stringBuilder.toString());
            }

            sourceArchive3 = (SourceArchive) ((Entry) hashMap.entrySet().iterator().next()).getValue();
        } else {
            sourceArchive3 = (SourceArchive) ((Entry) hashMap.entrySet().iterator().next()).getValue();
        }

        TreeSet treeSet = new TreeSet();
        Set set1 = setMultiMap.getValues(sourceArchive3);
        if (set1 != null) {
            treeSet.addAll(set1);
        }

        Set set2 = setMultiMap1.getValues(sourceArchive3);
        if (set2 != null) {
            treeSet.addAll(set2);
        }

        return treeSet;
    }

    public boolean isEndOfStream() {
        return this.endOfStream;
    }

    public void markAsFirstSection() {
        this.firstSection = true;
    }

    public void writeSection(PrintWriter printWriter, SourceArchive sourceArchive1, Map map1, SetMultiMap setMultiMap,
            SetMultiMap setMultiMap1) throws ZKMException {
        printWriter.println(this.jarName);
        Set set1 = this.resolveEntries(this.jarName, sourceArchive1, map1, setMultiMap, setMultiMap1);
        ArrayList arrayList;
        if (set1 != null) {
            this.entries = new ArrayList(set1);
            arrayList = this.entries;
        } else {
            arrayList = this.entries;
        }

        Iterator iterator = arrayList.iterator();

        while (iterator.hasNext()) {
            String message = (String) iterator.next();
            printWriter.println(message);
        }

        printWriter.println();
    }
}
